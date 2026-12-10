package com.fitness.tracker.entity;

import com.fitness.tracker.entity.enums.ClassStatus;
import com.fitness.tracker.exception.ClassFullException;
import com.fitness.tracker.exception.ClassNotOpenException;
import com.fitness.tracker.exception.InvalidStateException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FitnessClassTest {

    @Test
    void takingTheLastSpotMakesTheClassFull() {
        FitnessClass fitnessClass = classWithCapacity(2);

        fitnessClass.reserveSpot();
        assertThat(fitnessClass.getStatus()).isEqualTo(ClassStatus.OPEN);

        fitnessClass.reserveSpot();
        assertThat(fitnessClass.getBookedCount()).isEqualTo(2);
        assertThat(fitnessClass.getStatus()).isEqualTo(ClassStatus.FULL);
    }

    @Test
    void cannotBookAFullClass() {
        FitnessClass fitnessClass = classWithCapacity(1);
        fitnessClass.reserveSpot();

        assertThatThrownBy(fitnessClass::reserveSpot).isInstanceOf(ClassFullException.class);
    }

    @Test
    void cannotBookACompletedClass() {
        FitnessClass fitnessClass = classWithCapacity(5);
        fitnessClass.complete();

        assertThatThrownBy(fitnessClass::reserveSpot).isInstanceOf(ClassNotOpenException.class);
    }

    @Test
    void releasingASpotReopensAFullClass() {
        FitnessClass fitnessClass = classWithCapacity(1);
        fitnessClass.reserveSpot();

        fitnessClass.releaseSpot();

        assertThat(fitnessClass.getBookedCount()).isZero();
        assertThat(fitnessClass.getStatus()).isEqualTo(ClassStatus.OPEN);
    }

    @Test
    void cannotCompleteAClassTwice() {
        FitnessClass fitnessClass = classWithCapacity(1);
        fitnessClass.complete();

        assertThatThrownBy(fitnessClass::complete).isInstanceOf(InvalidStateException.class);
    }

    private static FitnessClass classWithCapacity(int capacity) {
        FitnessClass fitnessClass = new FitnessClass();
        fitnessClass.setMaxCapacity(capacity);
        return fitnessClass;
    }
}
