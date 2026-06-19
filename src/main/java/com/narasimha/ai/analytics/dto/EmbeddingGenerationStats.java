package com.narasimha.ai.analytics.dto;

public class EmbeddingGenerationStats {

    private int processed;
    private int generated;
    private int skipped;
    private int failed;

    public EmbeddingGenerationStats() {
    }

    public EmbeddingGenerationStats(int processed, int generated, int skipped, int failed) {
        this.processed = processed;
        this.generated = generated;
        this.skipped = skipped;
        this.failed = failed;
    }

    public int getProcessed() {
        return processed;
    }

    public void setProcessed(int processed) {
        this.processed = processed;
    }

    public int getGenerated() {
        return generated;
    }

    public void setGenerated(int generated) {
        this.generated = generated;
    }

    public int getSkipped() {
        return skipped;
    }

    public void setSkipped(int skipped) {
        this.skipped = skipped;
    }

    public int getFailed() {
        return failed;
    }

    public void setFailed(int failed) {
        this.failed = failed;
    }

    @Override
    public String toString() {
        return "Processed: " + processed + "\n" +
               "Generated: " + generated + "\n" +
               "Skipped: " + skipped + "\n" +
               "Failed: " + failed;
    }
}
