package com.xceltechsolutions.etracker.exercise;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

//
@RestController
@RequestMapping("/api/v1/exercises")
public class ExerciseController {
    //
    private final ExerciseRepository exerciseRepository;

    public ExerciseController(ExerciseRepository exerciseRepository) {
        this.exerciseRepository = exerciseRepository;
    }

    // get all exercises
    @GetMapping("")
    public ResponseEntity<List<Exercise>> getAllExercises() {
        return new ResponseEntity<List<Exercise>>(exerciseRepository.findAll(), HttpStatus.OK);
    }

    // get exercise by id
    @GetMapping("/{id}")
    public ResponseEntity<Exercise> getSingleExercise(@PathVariable UUID id) {
        Exercise exercise = exerciseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exercise " + id + " not found"));
        return new ResponseEntity<>(exercise, HttpStatus.OK);
    }

    // create an exercise
    @PostMapping
    public ResponseEntity<Exercise> createExercise(@Valid @RequestBody Exercise exercise) {
        Exercise created = exerciseRepository.createExercise(exercise);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created); // 201 + Location: /api/v1/exercises/{id}
    }

    // update an exercise
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PutMapping("/{id}")
    public ResponseEntity<Void> modifyExercise(@RequestBody Exercise exercise, @PathVariable("id") UUID id) {
        exerciseRepository.updateExercise(exercise, id);
        return ResponseEntity.noContent().build(); // 204 No Content for successful update
    }

    // delete an exercise by id
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{id}")
    public void deleteExercise(@PathVariable UUID id) {
        exerciseRepository.deleteById(id);
    }

//     // delete all exercises
//     @ResponseStatus(HttpStatus.NO_CONTENT)
//     @DeleteMapping("/clearAll")
//     public void deleteAllExercise() {
//         exerciseService.deleteAllExercise();
//     }
}
