package com.awards.awards.config;

import com.awards.awards.model.Movie;
import com.awards.awards.repository.MovieRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Configuration
public class DataLoader {

  private static final Logger log = LoggerFactory.getLogger(DataLoader.class);
  private static final String EXPECTED_HEADER = "year;title;studios;producers;winner";

  @Bean
  CommandLineRunner loadDatabase(MovieRepository movieRepository,
                                 @Value("${awards.csv.location:classpath:movielist.csv}") Resource csv) {
    return args -> {
      List<Movie> movies;
      try (Reader reader = new InputStreamReader(csv.getInputStream(), StandardCharsets.UTF_8)) {
        movies = parse(reader);
      } catch (IOException e) {
        throw new UncheckedIOException("Could not read movie list " + csv.getDescription(), e);
      }
      movieRepository.saveAll(movies);
      log.info("Loaded {} movies from {}", movies.size(), csv.getDescription());
    };
  }

  /** Parses the semicolon-separated movie list. Fails fast on any malformed line. */
  static List<Movie> parse(Reader source) throws IOException {
    BufferedReader reader = new BufferedReader(source);
    String header = reader.readLine();
    if (header == null) {
      throw new IllegalStateException("Movie list is empty");
    }
    header = header.replace("﻿", "").trim();
    if (!EXPECTED_HEADER.equalsIgnoreCase(header)) {
      throw new IllegalStateException("Unexpected movie list header: " + header);
    }

    List<Movie> movies = new ArrayList<>();
    String line;
    int lineNumber = 1;
    while ((line = reader.readLine()) != null) {
      lineNumber++;
      if (line.isBlank()) {
        continue;
      }
      String[] fields = line.split(";", -1);
      if (fields.length != 5) {
        throw new IllegalStateException(
            "Line " + lineNumber + ": expected 5 fields but found " + fields.length);
      }
      int year;
      try {
        year = Integer.parseInt(fields[0].trim());
      } catch (NumberFormatException e) {
        throw new IllegalStateException("Line " + lineNumber + ": invalid year '" + fields[0] + "'", e);
      }
      boolean winner = "yes".equalsIgnoreCase(fields[4].trim());
      movies.add(new Movie(year, fields[1].trim(), fields[2].trim(), fields[3].trim(), winner));
    }
    return movies;
  }
}
