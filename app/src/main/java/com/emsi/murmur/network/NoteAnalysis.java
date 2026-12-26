/*
 * Projet : Murmur
 * Fichier : NoteAnalysis.java
 * Description : Resultat de l'analyse renvoye par le serveur
 */
package com.emsi.murmur.network;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class NoteAnalysis {

    public String title;
    public String category;
    public String summary;
    public String keyPoints;
    public String transcript;

    public static NoteAnalysis fromJson(JSONObject json) throws JSONException {
        NoteAnalysis analysis = new NoteAnalysis();
        analysis.title = json.getString("titre");
        analysis.category = json.getString("categorie");
        analysis.summary = json.getString("resume");
        analysis.keyPoints = joinLines(json.getJSONArray("points_cles"));
        analysis.transcript = json.getString("transcription");
        return analysis;
    }

    private static String joinLines(JSONArray points) throws JSONException {
        StringBuilder lines = new StringBuilder();
        for (int i = 0; i < points.length(); i++) {
            if (i > 0) {
                lines.append("\n");
            }
            lines.append(points.getString(i));
        }
        return lines.toString();
    }
}
