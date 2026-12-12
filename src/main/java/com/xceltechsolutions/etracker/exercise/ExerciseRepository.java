package com.xceltechsolutions.etracker.exercise;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ExerciseRepository {

    private static final Logger log = LoggerFactory.getLogger(ExerciseRepository.class);
    private final JdbcClient jdbcClient;

    public ExerciseRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public List<Exercise> findAll() {
        return jdbcClient.sql("SELECT * FROM exercise")
                .query(Exercise.class)
                .list();
    }

    // READ SINGLE
    public Optional<Exercise> findById(UUID id) {
        return jdbcClient.sql("SELECT id, nameOfExercise, description, duration, numberOfSets, numberOfReps, timeCreated, timeUpdated FROM exercise WHERE id = :id")
                .param("id", id)
                .query(Exercise.class)
                .optional();
    }

    // CREATE
    // The database assigns the id (gen_random_uuid()), so any id in the request is ignored.
    // Missing timestamps default to now. Returns the saved row, including its new id.
    public Exercise createExercise(Exercise exercise) {
        LocalDateTime now = LocalDateTime.now();
        return jdbcClient
                .sql("INSERT INTO exercise(nameOfExercise, description, duration, numberOfSets, numberOfReps, timeCreated, timeUpdated) " +
                        "VALUES(:nameOfExercise, :description, :duration, :numberOfSets, :numberOfReps, :timeCreated, :timeUpdated) " +
                        "RETURNING id, nameOfExercise, description, duration, numberOfSets, numberOfReps, timeCreated, timeUpdated")
                .param("nameOfExercise", exercise.nameOfExercise())
                .param("description", exercise.description())
                .param("duration", exercise.duration())
                .param("numberOfSets", exercise.numberOfSets())
                .param("numberOfReps", exercise.numberOfReps())
                .param("timeCreated", exercise.timeCreated() != null ? exercise.timeCreated() : now)
                .param("timeUpdated", exercise.timeUpdated() != null ? exercise.timeUpdated() : now)
                .query(Exercise.class)
                .single();
    }

    // UPDATE EXERCISE
    // A missing timeCreated keeps the stored value; a missing timeUpdated defaults to now.
    public void updateExercise(Exercise exercise, UUID id) {
        var updated = jdbcClient.sql("UPDATE exercise SET nameOfExercise = :nameOfExercise, description = :description, " +
                        "duration = :duration, numberOfSets = :numberOfSets, numberOfReps = :numberOfReps, " +
                        "timeCreated = COALESCE(:timeCreated, timeCreated), timeUpdated = :timeUpdated WHERE id = :id")
                .param("nameOfExercise", exercise.nameOfExercise())
                .param("description", exercise.description())
                .param("duration", exercise.duration())
                .param("numberOfSets", exercise.numberOfSets())
                .param("numberOfReps", exercise.numberOfReps())
                .param("timeCreated", exercise.timeCreated())
                .param("timeUpdated", exercise.timeUpdated() != null ? exercise.timeUpdated() : LocalDateTime.now())
                .param("id", id)
                .update();

        if (updated == 0) {
            throw new ResourceNotFoundException("Exercise " + id + " not found");
        }
    }

    // DELETE SINGLE EXERCISE
    public void deleteById(UUID id) {
        var updated = jdbcClient.sql("DELETE FROM exercise WHERE id = :id")
                .param("id", id)
                .update();

        if (updated == 0) {
            throw new ResourceNotFoundException("Exercise " + id + " not found");
        }
    }

    //    // DELETE ALL EXERCISES
    //    public void deleteAll() {
    //        exercises.clear();
    //    }

    public int countExercise() {
        return jdbcClient.sql("SELECT COUNT(*) FROM exercise")
                .query(Integer.class)
                .single();
    }

    public void saveAll(List<Exercise> exercises) {
        exercises.stream().forEach(this::createExercise);
    }

}