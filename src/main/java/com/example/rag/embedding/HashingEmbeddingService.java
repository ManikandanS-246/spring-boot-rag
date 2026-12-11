package com.example.rag.embedding;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Set;

/**
 * Offline embedder using the "hashing trick" (sparse bag-of-words folded into a fixed-size,
 * signed vector with sub-linear term frequency). No API key or model download required,
 * so the project runs out of the box. Swap to OpenAI with rag.provider=openai.
 */
@Service
@ConditionalOnProperty(name = "rag.provider", havingValue = "local", matchIfMissing = true)
public class HashingEmbeddingService implements EmbeddingService {

    private static final int DIM = 1024;
    private static final Set<String> STOP = Set.of(
            "a", "an", "the", "and", "or", "of", "to", "in", "on", "for", "is", "are", "was", "were",
            "be", "it", "this", "that", "with", "as", "by", "at", "from", "what", "which", "who",
            "how", "do", "does", "did", "i", "you", "we", "they", "can", "has", "have", "had");

    @Override
    public float[] embed(String text) {
        float[] v = new float[DIM];
        java.util.Map<String, Integer> tf = new java.util.HashMap<>();
        for (String t : tokenize(text)) {
            tf.merge(t, 1, Integer::sum);
        }
        for (var e : tf.entrySet()) {
            int h = mix(e.getKey().hashCode());
            int idx = Math.floorMod(h, DIM);
            float sign = ((h >>> 31) == 0) ? 1f : -1f;
            v[idx] += sign * (float) (1.0 + Math.log(e.getValue()));
        }
        return normalize(v);
    }

    public static java.util.List<String> tokenize(String text) {
        java.util.List<String> out = new java.util.ArrayList<>();
        for (String t : text.toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{Nd}]+")) {
            if (t.length() > 1 && !STOP.contains(t)) {
                out.add(stem(t));
            }
        }
        return out;
    }

    private static String stem(String t) {
        if (t.length() > 4 && t.endsWith("ing")) return t.substring(0, t.length() - 3);
        if (t.length() > 3 && t.endsWith("es")) return t.substring(0, t.length() - 2);
        if (t.length() > 3 && t.endsWith("s")) return t.substring(0, t.length() - 1);
        return t;
    }

    private static int mix(int h) {
        h ^= (h >>> 16);
        h *= 0x85ebca6b;
        h ^= (h >>> 13);
        h *= 0xc2b2ae35;
        h ^= (h >>> 16);
        return h;
    }

    static float[] normalize(float[] v) {
        double sum = 0;
        for (float x : v) sum += x * x;
        double norm = Math.sqrt(sum);
        if (norm == 0) return v;
        for (int i = 0; i < v.length; i++) v[i] /= (float) norm;
        return v;
    }
}
