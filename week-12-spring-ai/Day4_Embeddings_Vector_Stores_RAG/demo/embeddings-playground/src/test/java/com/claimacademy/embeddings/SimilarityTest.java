package com.claimacademy.embeddings;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

/** The math behind vector search, on tiny 2-number vectors you can draw on the board. */
class SimilarityTest {

    @Test
    void sameDirectionIsOne() {
        assertThat(Similarity.cosine(new float[]{1, 2}, new float[]{2, 4})).isCloseTo(1.0, within(1e-9));
    }

    @Test
    void rightAngleIsZero() {
        assertThat(Similarity.cosine(new float[]{1, 0}, new float[]{0, 1})).isCloseTo(0.0, within(1e-9));
    }

    @Test
    void fortyFiveDegreesIsAbout0_707() {
        assertThat(Similarity.cosine(new float[]{1, 0}, new float[]{1, 1})).isCloseTo(0.707, within(0.001));
    }

    @Test
    void vectorsFromDifferentModelsCannotBeCompared() {
        assertThatThrownBy(() -> Similarity.cosine(new float[]{1, 2, 3}, new float[]{1, 2}))
                .hasMessageContaining("same embedding model");
    }
}
