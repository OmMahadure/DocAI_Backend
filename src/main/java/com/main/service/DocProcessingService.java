package com.main.service;

import java.io.IOException;

import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class DocProcessingService {
	
	private Tika tika=new Tika();
	// Tika returns only the first 100,000 characters by default; -1 removes the limit
		{
			tika.setMaxStringLength(-1);
		}
	
	public String extractText(MultipartFile file) throws IOException, TikaException{
		return tika.parseToString(file.getInputStream());
	}
	
}
