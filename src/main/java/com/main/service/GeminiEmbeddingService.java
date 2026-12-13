package com.main.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.google.genai.Client;
import com.google.genai.errors.ClientException;
import com.google.genai.types.EmbedContentConfig;
import com.google.genai.types.EmbedContentResponse;

@Service
public class GeminiEmbeddingService {

	private Client geminiClient;
	
	public GeminiEmbeddingService(Client geminiClient) {
		this.geminiClient=geminiClient;
		
	}
	
	public List<Float> generateEmbedding(String text){
		
		EmbedContentConfig config=EmbedContentConfig.builder()
				.outputDimensionality(768)
				.build();
		
		// Retry when Gemini says the rate limit is reached (429)
				EmbedContentResponse response=null;
				
				for(int attempt=1; response==null; attempt++) {
					try {
						response=geminiClient.models.embedContent("gemini-embedding-001",text,config);
					} catch(ClientException e) {
						if(e.code()!=429 || attempt==5) throw e;
						try {
							Thread.sleep(60_000); // wait for the per-minute limit to reset
						} catch(InterruptedException ie) {
							Thread.currentThread().interrupt();
							throw e;
						}
					}
				}	
	return response.embeddings()
			.orElseThrow(()->new RuntimeException("No embedding returned"))
			.get(0)
			.values()
			.orElseThrow(()->new RuntimeException("Embedding value are empty"));
	}
}
