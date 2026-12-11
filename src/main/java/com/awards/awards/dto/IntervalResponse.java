package com.awards.awards.dto;

import java.util.List;

public record IntervalResponse(List<ProducerInterval> min, List<ProducerInterval> max) {
}
