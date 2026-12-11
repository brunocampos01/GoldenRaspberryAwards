package com.awards.awards.service;

import com.awards.awards.dto.IntervalResponse;
import com.awards.awards.dto.ProducerInterval;
import com.awards.awards.model.Movie;
import com.awards.awards.repository.MovieRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AwardServiceTest {

  private final MovieRepository repository = mock(MovieRepository.class);
  private final AwardService service = new AwardService(repository);

  private static Movie winner(int year, String producers) {
    return new Movie(year, "t" + year, "s", producers, true);
  }

  @Test
  void splitsCommaAndOxfordCommaSeparatedProducers() {
    assertThat(AwardService.splitProducers("Debra Hayward, Tim Bevan, Eric Fellner, and Tom Hooper"))
        .containsExactly("Debra Hayward", "Tim Bevan", "Eric Fellner", "Tom Hooper");
    assertThat(AwardService.splitProducers("Ann, Bob and Andy Sandberg"))
        .containsExactly("Ann", "Bob", "Andy Sandberg");
    assertThat(AwardService.splitProducers("  ")).isEmpty();
    assertThat(AwardService.splitProducers(null)).isEmpty();
  }

  @Test
  void returnsEmptyListsWhenNoProducerWonTwice() {
    when(repository.findByWinnerTrue()).thenReturn(List.of(winner(2000, "A"), winner(2001, "B")));

    IntervalResponse response = service.calculateIntervals();

    assertThat(response.min()).isEmpty();
    assertThat(response.max()).isEmpty();
  }

  @Test
  void usesConsecutiveWinsAndReturnsAllTiesSortedByProducer() {
    when(repository.findByWinnerTrue()).thenReturn(List.of(
        winner(2012, "Bo"),
        winner(1980, "Zed"),
        winner(2011, "Amy, and Bo"),
        winner(1990, "Amy"),
        winner(2000, "Zed"),
        winner(2010, "Amy")));

    IntervalResponse response = service.calculateIntervals();

    assertThat(response.min()).containsExactly(
        new ProducerInterval("Amy", 1, 2010, 2011),
        new ProducerInterval("Bo", 1, 2011, 2012));
    assertThat(response.max()).containsExactly(
        new ProducerInterval("Amy", 20, 1990, 2010),
        new ProducerInterval("Zed", 20, 1980, 2000));
  }
}
