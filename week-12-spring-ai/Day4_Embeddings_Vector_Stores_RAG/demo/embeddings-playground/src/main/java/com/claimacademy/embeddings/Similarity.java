package com.claimacademy.embeddings;

/**
 * Cosine similarity: how much two vectors point in the same direction.
 *   1.0 = same direction (same meaning)   0 = unrelated   (negative = opposite, rare for text)
 * We write it ourselves once so it is not magic. Vector stores do exactly this, very fast.
 */
public final class Similarity {

    private Similarity() {
    }

    public static double cosine(float[] a, float[] b) {
        if (a.length != b.length) {
            throw new IllegalArgumentException("Vectors must have the same length (same embedding model!)");
        }
        double dot = 0;
        double lengthA = 0;
        double lengthB = 0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];          // multiply matching numbers and add them up
            lengthA += a[i] * a[i];
            lengthB += b[i] * b[i];
        }
        return dot / (Math.sqrt(lengthA) * Math.sqrt(lengthB));
    }

    /** A rough label for the class. Real thresholds depend on the model: measure, don't guess. */
    public static String describe(double score) {
        if (score >= 0.7) return "very similar meaning";
        if (score >= 0.45) return "related";
        if (score >= 0.25) return "a little related";
        return "unrelated";
    }
}
