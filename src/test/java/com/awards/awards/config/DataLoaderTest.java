package com.awards.awards.config;

import com.awards.awards.model.Movie;
import org.junit.jupiter.api.Test;

import java.io.StringReader;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DataLoaderTest {

  private static final String HEADER = "year;title;studios;producers;winner\r\n";

  @Test
  void parsesRowsWithCrlfBomAndEmptyWinner() throws Exception {
    List<Movie> movies = DataLoader.parse(new StringReader("\uFEFF" + HEADER
        + "1980;Can't Stop the Music;AFD;Allan Carr;yes\r\n"
        + "1980;Cruising;Lorimar;Jerry Weintraub;\r\n"
        + "\r\n"));

    assertThat(movies).hasSize(2);
    assertThat(movies.get(0).isWinner()).isTrue();
    assertThat(movies.get(0).getProducers()).isEqualTo("Allan Carr");
    assertThat(movies.get(1).isWinner()).isFalse();
  }

  @Test
  void failsFastOnMalformedLines() {
    assertThatThrownBy(() -> DataLoader.parse(new StringReader(HEADER + "19x0;T;S;P;yes\n")))
        .hasMessageContaining("Line 2").hasMessageContaining("invalid year");
    assertThatThrownBy(() -> DataLoader.parse(new StringReader(HEADER + "1980;T;S\n")))
        .hasMessageContaining("expected 5 fields");
    assertThatThrownBy(() -> DataLoader.parse(new StringReader("a;b\n")))
        .hasMessageContaining("Unexpected movie list header");
    assertThatThrownBy(() -> DataLoader.parse(new StringReader("")))
        .hasMessageContaining("empty");
  }
}
