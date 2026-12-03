package com.nikhila.bankassistant.embedding;

public interface EmbeddingClient {

    float[] embed(String text);

    String modelName();
}