package org.example.todo.service;

import org.example.todo.model.Task;
import org.example.todo.model.User;
import org.example.todo.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskService {
    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public Task addTask(User owner, String description) {
        Task task = new Task();
        task.setOwner(owner);
        task.setDescription(description);
        task.setDone(false);
        return taskRepository.save(task);
    }

    public List<Task> getTasks(User owner) {
        return taskRepository.findByOwner(owner);
    }

    public void toggleTask(Long id) {
        taskRepository.findById(id).ifPresent(task -> {
            task.setDone(!task.isDone());
            taskRepository.save(task);
        });
    }

    public void deleteTask(Long id) {
        taskRepository.deleteById(id);
    }
}
