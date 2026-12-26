/*
 * Projet : Murmur
 * Fichier : AnalysisService.java
 * Description : Appel du serveur d'analyse avec Volley
 */
package com.emsi.murmur.network;

import android.content.Context;
import android.util.Base64;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.emsi.murmur.BuildConfig;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public class AnalysisService {

    private static final String ANALYSES_URL = BuildConfig.SERVER_URL + "/analyses";
    private static final int TIMEOUT_MS = 60000;

    private final RequestQueue queue;

    public AnalysisService(Context context) {
        queue = Volley.newRequestQueue(context.getApplicationContext());
    }

    public void analyse(File audio, Response.Listener<NoteAnalysis> success, Response.ErrorListener error) {
        JSONObject body;
        try {
            body = new JSONObject();
            body.put("audio", Base64.encodeToString(Files.readAllBytes(audio.toPath()), Base64.NO_WRAP));
            body.put("mime_type", "audio/m4a");
        } catch (IOException | JSONException e) {
            error.onErrorResponse(new VolleyError(e));
            return;
        }
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, ANALYSES_URL, body,
                response -> deliver(response, success, error), error);
        request.setRetryPolicy(new DefaultRetryPolicy(TIMEOUT_MS, 0, 1f));
        request.setTag(this);
        queue.add(request);
    }

    public void cancel() {
        queue.cancelAll(this);
    }

    private void deliver(JSONObject response, Response.Listener<NoteAnalysis> success, Response.ErrorListener error) {
        try {
            success.onResponse(NoteAnalysis.fromJson(response));
        } catch (JSONException e) {
            error.onErrorResponse(new VolleyError(e));
        }
    }
}
