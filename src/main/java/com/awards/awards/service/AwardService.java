package com.awards.awards.service;

import com.awards.awards.dto.IntervalResponse;
import com.awards.awards.dto.ProducerInterval;
import com.awards.awards.model.Movie;
import com.awards.awards.repository.MovieRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Pattern;

@Service
public class AwardService {

  // Splits "A, B and C", "A, B, and C" and "A and B" into individual names.
  private static final Pattern PRODUCER_SEPARATOR =
      Pattern.compile("\\s*,\\s*(?:and\\s+)?|\\s+and\\s+");

  private static final Comparator<ProducerInterval> OUTPUT_ORDER =
      Comparator.comparing(ProducerInterval::producer).thenComparingInt(ProducerInterval::previousWin);

  private final MovieRepository movieRepository;

  public AwardService(MovieRepository movieRepository) {
    this.movieRepository = movieRepository;
  }

  @Transactional(readOnly = true)
  public IntervalResponse calculateIntervals() {
    Map<String, List<Integer>> winsByProducer = new TreeMap<>();
    for (Movie movie : movieRepository.findByWinnerTrue()) {
      for (String producer : splitProducers(movie.getProducers())) {
        winsByProducer.computeIfAbsent(producer, k -> new ArrayList<>()).add(movie.getYear());
      }
    }

    List<ProducerInterval> intervals = new ArrayList<>();
    winsByProducer.forEach((producer, years) -> {
      List<Integer> sorted = years.stream().sorted().toList();
      for (int i = 1; i < sorted.size(); i++) {
        int previous = sorted.get(i - 1);
        int following = sorted.get(i);
        intervals.add(new ProducerInterval(producer, following - previous, previous, following));
      }
    });

    if (intervals.isEmpty()) {
      return new IntervalResponse(List.of(), List.of());
    }

    int min = intervals.stream().mapToInt(ProducerInterval::interval).min().getAsInt();
    int max = intervals.stream().mapToInt(ProducerInterval::interval).max().getAsInt();
    return new IntervalResponse(withInterval(intervals, min), withInterval(intervals, max));
  }

  static List<String> splitProducers(String producers) {
    if (producers == null || producers.isBlank()) {
      return List.of();
    }
    return Arrays.stream(PRODUCER_SEPARATOR.split(producers.trim()))
        .map(String::trim)
        .filter(name -> !name.isEmpty())
        .distinct()
        .toList();
  }

  private static List<ProducerInterval> withInterval(List<ProducerInterval> intervals, int interval) {
    return intervals.stream()
        .filter(i -> i.interval() == interval)
        .sorted(OUTPUT_ORDER)
        .toList();
  }
}
