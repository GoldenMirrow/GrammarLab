package com.Grammar.Lab;

import android.app.Activity;
import android.content.res.AssetManager;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.Html;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.view.Window;
import com.Grammar.Lab.Anim;
import com.Grammar.Lab.FuenteAplicador;
import org.json.JSONArray;
import org.json.JSONObject;
import android.graphics.Typeface;
import android.view.ViewGroup;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Locale;
import android.app.usage.*;


public class MainActivity extends Activity {

   
    private LinearLayout layoutPrincipal, layoutEpist, layoutDiccionario;
    private EditText inputPrincipal, inputEpist, inputDicc;
    private TextView resultPrincipal, resultEpist, resultDicc;
    private Button btnAnalizarPrincipal, btnAnalizarEpist, btnAnalizarDicc;
    private Button btnNavPrincipal, btnNavEpist, btnNavDicc;

    
    private HashSet<String> advSet = new HashSet<String>();
    private HashSet<String> sustSet = new HashSet<String>();
    private HashSet<String> verbSet = new HashSet<String>();
    private HashSet<String> adjSet = new HashSet<String>();
    private HashSet<String> detSet = new HashSet<String>();
    private HashSet<String> pronSet = new HashSet<String>();
    private HashSet<String> prepSet = new HashSet<String>();
    private HashSet<String> conjSet = new HashSet<String>();
    private HashSet<String> interjSet = new HashSet<String>();

    
    private String[] nounSuffixes = {"ción","miento","amiento","ista","or","ora","ante","encia","idad","ura","ario","aje","sión","ez","eza","ía"};
    private String[] verbSuffixes = {"ar","er","ir","ado","ido","ando","iendo","aba","ía","iste","aste","aron","ieron","amos","emos","imos","arán","erá","irá","aría"};

	private String procesarRespuesta(String raw) {
		StringBuilder html = new StringBuilder();

		// Aplicar color y tamaño a títulos
		raw = raw.replace("Etimología:", "<font color='blue'><b><big>Etimología:</big></b></font>");
		raw = raw.replace("Epistemología:", "<font color='green'><b><big>Epistemología:</big></b></font>");
		raw = raw.replace("Ejemplos en oraciones:", "<font color='purple'><b><big>Ejemplos en oraciones:</big></b></font>");
		// Aplicar color y tamaño a títulos del diccionario
		raw = raw.replace("Definición:", "<font color='blue'><b><big>Definición:</big></b></font>");
		raw = raw.replace("Categoría gramatical:", "<font color='green'><b><big>Categoría gramatical:</big></b></font>");
		raw = raw.replace("Sinónimos:", "<font color='purple'><b><big>Sinónimos:</big></b></font>");
		raw = raw.replace("Antónimos:", "<font color='yellow'><b><big>Antónimos:</big></b></font>");
		raw = raw.replace("Ejemplo de uso:", "<font color='white'><b><big>Ejemplo de uso:</big></b></font>");
		// Convertir saltos de línea en <br/>
		raw = raw.replace("\n", "<br/>");

		html.append("<div style='font-size:16px;'>").append(raw).append("</div>");

		return html.toString();
	}
	
	
	
    private static final String GEMINI_API_KEY = "AIzaSyDv8hC0WsUBSa3maqGu25OXDZMGmoJiVSo";
	
	/**~~~~~~~~~~~~~~~~~~~~~~~~~
	CARGA DE LA FUENTE DE LETRAS
	~~~~~~~~~~~~~~~~~~~~~~~~~~**/
	
/**~~~~~~~~~~~~~~~~~~~~~~~~~~
CARGA DE LOS DICCIONARIOS JSON
~~~~~~~~~~~~~~~~~~~~~~~~~~**/
    @Override
    protected void onCreate(Bundle savedInstanceState) {
		requestWindowFeature(Window.FEATURE_NO_TITLE);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

		
		
		
        // 🧠 Carga la fuente personalizada desde assets
		Typeface fuenteGlobal = FuenteAplicador.obtenerFuente(this);

		// 📦 Aplica la fuente a toda la vista raíz de la actividad
		ViewGroup layoutRaiz = findViewById(android.R.id.content);
		FuenteAplicador.aplicarATodo(layoutRaiz, fuenteGlobal);
	
		
		
        layoutPrincipal = (LinearLayout) findViewById(R.id.layoutPrincipal);
        layoutEpist = (LinearLayout) findViewById(R.id.layoutEpistemologia);
        layoutDiccionario= (LinearLayout) findViewById(R.id.layoutDiccionario);
		
        inputPrincipal = (EditText) findViewById(R.id.inputPrincipal);
        inputEpist = (EditText) findViewById(R.id.inputEpist);
		inputDicc = (EditText) findViewById(R.id.inputDicc);
		
        resultPrincipal = (TextView) findViewById(R.id.resultPrincipal);
        resultEpist = (TextView) findViewById(R.id.resultEpist);
		resultDicc = (TextView) findViewById(R.id.resultDicc);
		
        btnAnalizarPrincipal = (Button) findViewById(R.id.btnAnalizarPrincipal);
        btnAnalizarEpist = (Button) findViewById(R.id.btnAnalizarEpist);
        btnAnalizarDicc = (Button) findViewById(R.id.btnAnalizarDicc);
		
        btnNavPrincipal = (Button) findViewById(R.id.btnNavPrincipal);
        btnNavEpist = (Button) findViewById(R.id.btnNavEpist);
		btnNavDicc = (Button) findViewById(R.id.btnNavDicc);
		
		
		
        try {
            loadIfExists("Adv.json", advSet);
            loadIfExists("Sust.json", sustSet);
            loadIfExists("Verb.json", verbSet);
            loadIfExists("Adj.json", adjSet);
            loadIfExists("Det.json", detSet);
            loadIfExists("Pron.json", pronSet);
            loadIfExists("Prep.json", prepSet);
            loadIfExists("Conj.json", conjSet);
            loadIfExists("Interj.json", interjSet);
        } catch (Exception e) {
            Toast.makeText(this, "Error cargando diccionarios: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
		/*~~~~~~~~~~~~~~~~~~~~\
		 CARGA DE LAS ANIMACIONES
		 \~~~~~~~~~~~~~~~~~~~*/
		btnNavPrincipal.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) {
					Anim.activarBoton(btnNavPrincipal);
					Anim.desactivarBoton(btnNavEpist);
					Anim.desactivarBoton(btnNavDicc);

					layoutPrincipal.setVisibility(View.VISIBLE);
					layoutEpist.setVisibility(View.GONE);
					layoutDiccionario.setVisibility(View.GONE);

					mostrarPrincipal(); // tu método personalizado
				}
			});

		btnNavEpist.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) {
					Anim.desactivarBoton(btnNavPrincipal);
					Anim.activarBoton(btnNavEpist);
					Anim.desactivarBoton(btnNavDicc);

					layoutPrincipal.setVisibility(View.GONE);
					layoutEpist.setVisibility(View.VISIBLE);
					layoutDiccionario.setVisibility(View.GONE);

					mostrarEpist(); // tu método personalizado
				}
			});

		btnNavDicc.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) {
					Anim.desactivarBoton(btnNavPrincipal);
					Anim.desactivarBoton(btnNavEpist);
					Anim.activarBoton(btnNavDicc);

					layoutPrincipal.setVisibility(View.GONE);
					layoutEpist.setVisibility(View.GONE);
					layoutDiccionario.setVisibility(View.VISIBLE);

					mostrarDicc(); // tu método personalizado
				}
			});
		
        
        btnAnalizarPrincipal.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) {
					analizarPrincipal();
				}
			});

		btnAnalizarEpist.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) {
					analizarEpist();
				}
			});

		btnAnalizarDicc.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) {
					analizarDicc();
				}
			});

       
        inputPrincipal.setText("Mi perro ladra fuerte");
    }

    private void loadIfExists(String filename, HashSet<String> set) throws Exception {
        try {
            AssetManager am = getAssets();
            InputStream is = am.open(filename);
            BufferedReader r = new BufferedReader(new InputStreamReader(is, "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = r.readLine()) != null) sb.append(line);
            r.close();
            String json = sb.toString().trim();
            if (json.length() == 0) return;
            JSONArray arr = new JSONArray(json);
            for (int i=0;i<arr.length();i++){
                String w = arr.getString(i);
                if (w != null) {
                    w = w.trim().toLowerCase(Locale.getDefault());
                    if (w.length()>0) set.add(w);
                }
            }
        } catch (Exception e) {
            
        }
    }

    private void analizarPrincipal() {
        String texto = inputPrincipal.getText().toString().trim();
        if (texto.length() == 0) {
            Toast.makeText(this, "Introduce una oración.", Toast.LENGTH_SHORT).show();
            return;
        }

        ArrayList<String> tokens = tokenize(texto);
        ArrayList<String> tags = new ArrayList<String>();

        
        for (int i=0;i<tokens.size();i++){
            String tk = tokens.get(i);
            String key = stripPunct(tk).toLowerCase(Locale.getDefault());
            String tag = tagFromDictionaries(key);
            tags.add(tag);
        }

        
        ArrayList<String> syntagmas = buildSyntagmas(tokens, tags);
		
		
		// CREACION DEL ARCHIVO HTML
		StringBuilder out = new StringBuilder();

		out.append("<div style='font-size:22px; font-weight:bold; color:#222;'>")
			.append(escapeHtml(texto))
			.append("</div>");

		out.append("<div style='font-size:16px;'>");
		for (int i = 0; i < tokens.size(); i++) {
			String token = escapeHtml(tokens.get(i));
			String tag = tags.get(i);
			String color = "#cccccc"; // default

			switch (tag) {
				case "SUST": color = "#F39C12"; break;      // naranja
				case "VERB": color = "#28B463"; break;      // verde
				case "ADJ":  color = "#AF7AC5"; break;      // violeta
				case "ADV":  color = "#E74C3C"; break;      // rojo
				case "PREP": color = "#3498DB"; break;      // azul claro
				case "DET":
				case "PRON": color = "#1ABC9C"; break;      // turquesa
				case "INTJ": color = "#D35400"; break;      // naranja oscuro
				case "CONJ": color = "#7F8C8D"; break;      // gris
			}

			out.append("<span style='color:").append(color)
				.append("; font-weight:bold;'>")
				.append(token)
				.append("</span> <i>(").append(tag).append(")</i>");

			if (i < tokens.size() - 1) out.append(" ");
		}
		out.append("</div><br/><br/>");

		out.append("<font color='blue'><big><big><b>Raíz del árbol:</b></big></big></font><br/>");

// === Sintagmas ===
		boolean tieneSN = false, tieneSV = false, tieneSP = false, tieneSADJ = false, 
			tieneSADV = false, tieneSDET = false, tieneSCC = false;

		StringBuilder sn = new StringBuilder();
		StringBuilder sv = new StringBuilder();
		StringBuilder sp = new StringBuilder();
		StringBuilder sadj = new StringBuilder();
		StringBuilder savd = new StringBuilder();
		StringBuilder sdet = new StringBuilder();
		StringBuilder scc = new StringBuilder();
		
		for (int i = 0; i < tokens.size(); i++) {
			String token = escapeHtml(tokens.get(i));
			String tag = tags.get(i);
			String color = "#BDC3C7"; // gris claro por defecto

			switch (tag) {
				case "SUST":
					tieneSN = true;
					color = "#F39C12"; // naranja
					sn.append("<div><span style='color:").append(color)
						.append("; font-weight:bold;'>")
						.append(token)
						.append("</span> <i>(").append(tag).append(")</i></div>");
					break;
				case "VERB":
					tieneSV = true;
					color = "#28B463"; // verde
					sv.append("<div><span style='color:").append(color)
						.append("; font-weight:bold;'>")
						.append(token)
						.append("</span> <i>(").append(tag).append(")</i></div>");
					break;
				case "PREP":
					tieneSP = true;
					color = "#3498DB"; // azul claro
					sp.append("<div><span style='color:").append(color)
						.append("; font-weight:bold;'>")
						.append(token)
						.append("</span> <i>(").append(tag).append(")</i></div>");
					break;
				case "ADJ":
					tieneSADJ = true;
					color = "#AF7AC5"; // violeta
					sadj.append("<div><span style='color:").append(color)
						.append("; font-weight:bold;'>")
						.append(token)
						.append("</span> <i>(").append(tag).append(")</i></div>");
					break;
				case "ADV":
					tieneSADV = true;
					color = "#E74C3C"; // rojo
					savd.append("<div><span style='color:").append(color)
						.append("; font-weight:bold;'>")
						.append(token)
						.append("</span> <i>(").append(tag).append(")</i></div>");
					break;
				case "DET":
				case "ART":
				case "PRON":
					tieneSDET = true;
					color = "#1ABC9C"; // turquesa
					sdet.append("<div><span style='color:").append(color)
						.append("; font-weight:bold;'>")
						.append(token)
						.append("</span> <i>(").append(tag).append(")</i></div>");
					break;
				case "INTJ":
					tieneSCC = true;
					color = "#D35400"; // naranja oscuro
					scc.append("<div><span style='color:").append(color)
						.append("; font-weight:bold;'>")
						.append(token)
						.append("</span> <i>(").append(tag).append(")</i></div>");
					break;
				default:
					// fallback: lo mando a nominal
					tieneSN = true;
					sn.append("<div><span style='color:").append(color)
						.append("; font-weight:bold;'>")
						.append(token)
						.append("</span> <i>(").append(tag).append(")</i></div>");
			}
		}

// Ahora imprimimos solo los sintagmas que existan
		if (tieneSN) {
			out.append("<div style='font-size:18px; font-weight:bold;'>Sintagma Nominal:</div>");
			out.append(sn.toString()).append("<br/>");
		}
		if (tieneSV) {
			out.append("<div style='font-size:18px; font-weight:bold;'>Sintagma Verbal:</div>");
			out.append(sv.toString()).append("<br/>");
		}
		if (tieneSP) {
			out.append("<div style='font-size:18px; font-weight:bold;'>Sintagma Preposicional:</div>");
			out.append(sp.toString()).append("<br/>");
		}
		if (tieneSADJ) {
			out.append("<div style='font-size:18px; font-weight:bold;'>Sintagma Adjetival:</div>");
			out.append(sadj.toString()).append("<br/>");
		}
		if (tieneSADV) {
			out.append("<div style='font-size:18px; font-weight:bold;'>Sintagma Adverbial:</div>");
			out.append(savd.toString()).append("<br/>");
		}
		if (tieneSDET) {
			out.append("<div style='font-size:18px; font-weight:bold;'>Sintagma Determinante:</div>");
			out.append(sdet.toString()).append("<br/>");
		}
		if (tieneSCC) {
			out.append("<div style='font-size:18px; font-weight:bold;'>CC:</div>");
			out.append(scc.toString()).append("<br/>");
		}

		resultPrincipal.setText(Html.fromHtml(out.toString()));
		resultPrincipal.setVisibility(View.VISIBLE);
		}
    
    private String tagFromDictionaries(String key) {
        if (key == null || key.length() == 0) return "PUNCT";
        if (advSet.contains(key)) return "ADV";
        if (detSet.contains(key)) return "DET";
        if (pronSet.contains(key)) return "PRON";
        if (sustSet.contains(key)) return "SUST";
        if (verbSet.contains(key)) return "VERB";
        if (adjSet.contains(key)) return "ADJ";
        if (prepSet.contains(key)) return "PREP";
        if (conjSet.contains(key)) return "CONJ";
        if (interjSet.contains(key)) return "INTJ";
        
        for (int i=0;i<verbSuffixes.length;i++){
            String s = verbSuffixes[i];
            if (key.endsWith(s) && key.length() > s.length()+1) return "VERB";
        }
        for (int i=0;i<nounSuffixes.length;i++){
            String s = nounSuffixes[i];
            if (key.endsWith(s) && key.length() > s.length()+1) return "SUST";
        }
        
        if (key.matches(".*(o|a|os|as|al|ble|ivo|iva)$")) return "ADJ";
        
        if (key.matches("^\\d+[\\d\\.,]*$")) return "NUM";
        
        return "SUST";
    }

   
    private ArrayList<String> buildSyntagmas(ArrayList<String> tokens, ArrayList<String> tags) {
        ArrayList<String> res = new ArrayList<String>();
        int N = tokens.size();

       
        int firstVerb = -1;
        for (int i=0;i<N;i++){
            if ("VERB".equals(tags.get(i))) { firstVerb = i; break; }
        }

       
        if (firstVerb > 0) {
            StringBuilder sn = new StringBuilder();
			sn.append("Sintagma Nominal: ");
			for (int i = 0; i < firstVerb; i++) {
				sn.append(stripPunct(tokens.get(i)));
				if (i < firstVerb - 1) sn.append(" ");
			}
			res.add(sn.toString());

		} else if (firstVerb == -1) {

			StringBuilder sn = new StringBuilder();
			sn.append("Sintagma Nominal: ");
			for (int i = 0; i < N; i++) {
				sn.append(stripPunct(tokens.get(i)));
				if (i < N - 1) sn.append(" ");
			}
			res.add(sn.toString());
			return res;
		}

// Sintagma Verbal: desde el primer verbo hasta el final
		StringBuilder sv = new StringBuilder();
		sv.append("Sintagma Verbal: ");
		for (int i = firstVerb; i < N; i++) {
			sv.append(stripPunct(tokens.get(i)));
			if (i < N - 1) sv.append(" ");
		}
		res.add(sv.toString());

		return res;
}
// -------------------------
// Diccionario
// -------------------------
    private void analizarDicc() {
        final String palabra = inputDicc.getText().toString().trim();
        if (palabra.length() == 0) {
            Toast.makeText(this, "Introduce una palabra.", Toast.LENGTH_SHORT).show();
            return;
        }

        // llamada a Gemini
        new GeminiTaskDicc(palabra).execute();
    }

    // -------------------------
    // Gemini IA Diccionario
    // -------------------------
    private class GeminiTaskDicc extends AsyncTask<Void, Void, String> {
        private String palabra;
        GeminiTaskDicc(String palabra) { this.palabra = palabra; }

        @Override
        protected void onPreExecute() {
            resultDicc.setText("Consultando Diccionario IA... espera.");
            resultDicc.setVisibility(View.VISIBLE);
        }

        @Override
        protected String doInBackground(Void... params) {
            HttpURLConnection conn = null;
            try {
                if (GEMINI_API_KEY == null || GEMINI_API_KEY.length() < 8) {
                    return "ERROR: Coloca tu API key en GEMINI_API_KEY dentro de MainActivity.";
                }

                // Prompt específico para Diccionario
                String prompt = "Eres un diccionario completo. Analiza la palabra \"" + palabra + "\" y responde estrictamente en el siguiente formato:\n\n" +
					"Definición:\n[Texto breve y claro]\n\n" +
					"Categoría gramatical:\n[Texto breve]\n\n" +
					"Sinónimos:\n[Lista separada por comas]\n\n" +
					"Antónimos:\n[Lista separada por comas]\n\n" +
					"Ejemplo de uso:\n[Una oración breve]\n\n" +
					"No incluyas introducciones, conclusiones ni comentarios adicionales. No uses símbolos decorativos, asteriscos, guiones, emojis ni comillas. Solo puntos y comas cuando sean necesarios.";
					
                String endpoint = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + GEMINI_API_KEY;
                URL url = new URL(endpoint);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setConnectTimeout(20000);
                conn.setReadTimeout(20000);
                conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");

                JSONObject body = new JSONObject();
                JSONArray contents = new JSONArray();
                JSONObject item = new JSONObject();
                JSONArray parts = new JSONArray();
                JSONObject p = new JSONObject();
                p.put("text", prompt);
                parts.put(p);
                item.put("parts", parts);
                contents.put(item);
                body.put("contents", contents);

                OutputStream os = conn.getOutputStream();
                BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(os, "UTF-8"));
                writer.write(body.toString());
                writer.flush();
                writer.close();
                os.close();

                int code = conn.getResponseCode();
                InputStream is;
                if (code >= 200 && code < 300) is = conn.getInputStream(); else is = conn.getErrorStream();

                BufferedReader reader = new BufferedReader(new InputStreamReader(is, "UTF-8"));
                StringBuilder respSb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) respSb.append(line);
                reader.close();

                String respStr = respSb.toString();

                try {
                    JSONObject respJson = new JSONObject(respStr);
                    if (respJson.has("candidates")) {
                        JSONArray cands = respJson.getJSONArray("candidates");
                        if (cands.length() > 0) {
                            JSONObject first = cands.getJSONObject(0);
                            if (first.has("content")) {
                                JSONObject content = first.getJSONObject("content");
                                if (content.has("parts")) {
                                    JSONArray partsArr = content.getJSONArray("parts");
                                    if (partsArr.length() > 0) {
                                        JSONObject p0 = partsArr.getJSONObject(0);
                                        String text = p0.optString("text", null);
                                        if (text != null && text.length() > 0) return text;
                                    }
                                }
                            }
                        }
                    }
                } catch (Exception e) {
                    // parse error -> devolver respuesta cruda
                }
                return respStr;
            } catch (Exception e) {
                return "Error petición IA: " + e.getMessage();
            } finally {
                if (conn != null) conn.disconnect();
            }
        }

        @Override
        protected void onPostExecute(String result) {
			String html = procesarRespuesta(result);
            resultDicc.setText(Html.fromHtml(html));
            resultDicc.setVisibility(View.VISIBLE);
        }
    }

    // -------------------------
    // Epistemología / Etimología
    // -------------------------
    private void analizarEpist() {
        final String palabra = inputEpist.getText().toString().trim();
        if (palabra.length() == 0) {
            Toast.makeText(this, "Introduce una palabra.", Toast.LENGTH_SHORT).show();
            return;
        }
        final String key = palabra.toLowerCase(Locale.getDefault());

       
        //StringBuilder local = new StringBuilder();
     //   boolean found = false;
   //     if (advSet.contains(key)) { local.append("Encontrado localmente: Adverbio\n"); found = true; }
//        if (sustSet.contains(key)) { local.append("Encontrado localmente: Sustantivo\n"); found = true; }
    //    if (verbSet.contains(key)) { local.append("Encontrado localmente: Verbo\n"); found = true; }
  //      if (adjSet.contains(key)) { local.append("Encontrado localmente: Adjetivo\n"); found = true; }
     //   if (detSet.contains(key)) { local.append("Encontrado localmente: Determinante\n"); found = true; }
    //    if (pronSet.contains(key)) { local.append("Encontrado localmente: Pronombre\n"); found = true; }
     //   if (prepSet.contains(key)) { local.append("Encontrado localmente: Preposición\n"); found = true; }
    //    if (conjSet.contains(key)) { local.append("Encontrado localmente: Conjunción\n"); found = true; }
 //       if (interjSet.contains(key)) { local.append("Encontrado localmente: Interjección\n"); found = true; }

  //      if (found) {
  //          local.append("\n(Para etimología/epistemología/ejemplos, pulsa de nuevo para consultar la IA online.)");
    //        resultEpist.setText(local.toString());
    //        resultEpist.setVisibility(View.VISIBLE);
    //        return;
     //   }

        // call Gemini
        new GeminiTask(palabra).execute();
    }

    // -------------------------
    // Gemini IA 
    // -------------------------
    private class GeminiTask extends AsyncTask<Void, Void, String> {
        private String palabra;
        GeminiTask(String palabra) { this.palabra = palabra; }

        @Override
        protected void onPreExecute() {
            resultEpist.setText("Consultando IA... espera.");
            resultEpist.setVisibility(View.VISIBLE);
        }

        @Override
        protected String doInBackground(Void... params) {
            HttpURLConnection conn = null;
            try {
                if (GEMINI_API_KEY == null || GEMINI_API_KEY.length() < 8) {
                    return "ERROR: Coloca tu API key en GEMINI_API_KEY dentro de MainActivity.";
                }

                String prompt = "Eres un experto en lingüística. Analiza la palabra \"" + palabra + "\" y responde estrictamente en el siguiente formato:\n\n" +
					"Etimología:\n[Explicación breve y clara]\n\n" +
					"Epistemología:\n[Explicación breve y clara]\n\n" +
					"Ejemplos en oraciones:\n- [Ejemplo 1]\n- [Ejemplo 2]\n\n" +
					"No incluyas introducciones, despedidas, ni símbolos decorativos. No uses asteriscos, guiones, emojis ni comillas. No agregues secciones adicionales. Solo responde con el contenido solicitado, usando saltos de línea para separar cada parte.";
					
                String endpoint = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + GEMINI_API_KEY;
                URL url = new URL(endpoint);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setConnectTimeout(20000);
                conn.setReadTimeout(20000);
                conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");

                JSONObject body = new JSONObject();
                JSONArray contents = new JSONArray();
                JSONObject item = new JSONObject();
                JSONArray parts = new JSONArray();
                JSONObject p = new JSONObject();
                p.put("text", prompt);
                parts.put(p);
                item.put("parts", parts);
                contents.put(item);
                body.put("contents", contents);

                OutputStream os = conn.getOutputStream();
                BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(os, "UTF-8"));
                writer.write(body.toString());
                writer.flush();
                writer.close();
                os.close();

                int code = conn.getResponseCode();
                InputStream is;
                if (code >= 200 && code < 300) is = conn.getInputStream(); else is = conn.getErrorStream();

                BufferedReader reader = new BufferedReader(new InputStreamReader(is, "UTF-8"));
                StringBuilder respSb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) respSb.append(line);
                reader.close();

                String respStr = respSb.toString();

                try {
                    JSONObject respJson = new JSONObject(respStr);
                    if (respJson.has("candidates")) {
                        JSONArray cands = respJson.getJSONArray("candidates");
                        if (cands.length() > 0) {
                            JSONObject first = cands.getJSONObject(0);
                            if (first.has("content")) {
                                JSONObject content = first.getJSONObject("content");
                                if (content.has("parts")) {
                                    JSONArray partsArr = content.getJSONArray("parts");
                                    if (partsArr.length() > 0) {
                                        JSONObject p0 = partsArr.getJSONObject(0);
                                        String text = p0.optString("text", null);
                                        if (text != null && text.length() > 0) return text;
                                    }
                                }
                            }
                        }
                    }
                } catch (Exception e) {
                    
                }
                return respStr;
            } catch (Exception e) {
                return "Error petición IA: " + e.getMessage();
            } finally {
                if (conn != null) conn.disconnect();
            }
        }
		
        @Override
        protected void onPostExecute(String result) {
            String html = procesarRespuesta(result);
			resultEpist.setText(Html.fromHtml(html));
            resultEpist.setVisibility(View.VISIBLE);
        }
    }

   
    private ArrayList<String> tokenize(String sentence) {
        ArrayList<String> toks = new ArrayList<String>();
        if (sentence == null) return toks;
        String s = sentence.replaceAll("([\\.,;:\\?\\!()\\[\\]\"])"," $1 ");
        s = s.replaceAll("\\s+", " ").trim();
        String[] parts = s.split(" ");
        for (int i=0;i<parts.length;i++){
            String p = parts[i].trim();
            if (p.length() > 0) toks.add(p);
        }
        return toks;
    }

    private String stripPunct(String t) {
        if (t == null) return "";
        return t.replaceAll("^[\\p{Punct}\\s]+|[\\p{Punct}\\s]+$", "");
    }

    private String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");
    }

    private void mostrarPrincipal() {
        layoutPrincipal.setVisibility(View.VISIBLE);
        layoutEpist.setVisibility(View.GONE);
		layoutDiccionario.setVisibility(View.GONE);
    }
    private void mostrarEpist() {
        layoutPrincipal.setVisibility(View.GONE);
        layoutEpist.setVisibility(View.VISIBLE);
		layoutDiccionario.setVisibility(View.GONE);
    }
	private void mostrarDicc() {
		layoutPrincipal.setVisibility(View.GONE);
		layoutEpist.setVisibility(View.GONE);
		layoutDiccionario.setVisibility(View.VISIBLE);
	}
}