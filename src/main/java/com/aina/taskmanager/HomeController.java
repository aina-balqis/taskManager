package com.aina.taskmanager.controller;

import com.aina.taskmanager.entity.Task;
import com.aina.taskmanager.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@Controller
public class HomeController {

    @Autowired
    private TaskRepository taskRepository;

    @GetMapping("/")
    public String home(Model model) {
        List<Task> taskList = taskRepository.findAll();
        model.addAttribute("tasks", taskList);
        return "home";
    }

    @PostMapping("/addTask")
    public String addTask(@RequestParam("taskName") String taskName,
                          @RequestParam(value = "priority", defaultValue = "MEDIUM") String priority,
                          @RequestParam(value = "category", defaultValue = "OTHER") String category,
                          @RequestParam(value = "dueDate", required = false) LocalDate dueDate,
                          @RequestParam(value = "notes", required = false) String notes) {
        Task task = new Task();
        task.setTaskName(taskName);
        task.setPriority(priority);
        task.setCategory(category);
        task.setDueDate(dueDate);
        task.setCompleted(false);
        task.setNotes(notes);
        taskRepository.save(task);
        return "redirect:/?success=true";
    }

    @GetMapping("/completeTask/{id}")
    public String completeTask(@PathVariable("id") int id) {
        Task task = taskRepository.findById(id).orElse(null);
        if (task != null && !task.isCompleted()) {
            task.setCompleted(true);
            taskRepository.save(task);
        }
        return "redirect:/";
    }

    @GetMapping("/uncompleteTask/{id}")
    public String uncompleteTask(@PathVariable("id") int id) {
        Task task = taskRepository.findById(id).orElse(null);
        if (task != null && task.isCompleted()) {
            task.setCompleted(false);
            taskRepository.save(task);
        }
        return "redirect:/";
    }

    @GetMapping("/deleteTask/{id}")
    public String deleteTask(@PathVariable("id") int id) {
        taskRepository.deleteById(id);
        return "redirect:/";
    }

    @GetMapping("/editTask/{id}")
    public String editTask(@PathVariable("id") int id, Model model) {
        Task task = taskRepository.findById(id).orElse(null);
        if (task == null) {
            return "redirect:/";
        }
        model.addAttribute("task", task);
        return "edit-task";
    }

    @PostMapping("/updateTask")
    public String updateTask(@RequestParam("id") int id,
                             @RequestParam("taskName") String taskName,
                             @RequestParam(value = "priority", required = false) String priority,
                             @RequestParam(value = "category", required = false) String category,
                             @RequestParam(value = "dueDate", required = false) LocalDate dueDate,
                             @RequestParam(value = "completed", required = false) String completed,
                             @RequestParam(value = "notes", required = false) String notes) {
        Task task = taskRepository.findById(id).orElse(null);
        if(task != null){
            task.setTaskName(taskName);
            if (priority != null && !priority.isEmpty()) task.setPriority(priority);
            if (category != null && !category.isEmpty()) task.setCategory(category);
            if (dueDate != null) task.setDueDate(dueDate);
            if (completed != null) {
                task.setCompleted(Boolean.parseBoolean(completed));
            }
            if (notes != null) task.setNotes(notes);
            taskRepository.save(task);
        }
        return "redirect:/";
    }
}