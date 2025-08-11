package com.literalura.literalura.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.literalura.literalura.dto.BookDTO;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

@Service
public class GutendexService {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public GutendexService() {
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
    }

    public List<BookDTO> searchBooks(String query) throws IOException, InterruptedException {
        String formattedQuery = query.replace(" ", "%20");
        URI uri = URI.create("https://gutendex.com/books?search=" + formattedQuery);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(uri)
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        JsonNode root = objectMapper.readTree(response.body());
        JsonNode results = root.path("results");

        List<BookDTO> books = new ArrayList<>();
        for (JsonNode result : results) {
            BookDTO book = objectMapper.treeToValue(result, BookDTO.class);
            books.add(book);
        }

        return books;
    }
}
