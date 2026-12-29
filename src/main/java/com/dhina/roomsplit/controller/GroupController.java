package com.dhina.roomsplit.controller;

import com.dhina.roomsplit.dto.*;
import com.dhina.roomsplit.service.GroupService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/groups")
@CrossOrigin(origins = "http://localhost:5173")
public class GroupController {
    private final GroupService groupService;
    public GroupController(GroupService groupService) { this.groupService = groupService; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GroupResponse createGroup(@Valid @RequestBody CreateGroupRequest request) {
        return groupService.createGroup(request);
    }

    @PostMapping("/join")
    @ResponseStatus(HttpStatus.CREATED)
    public GroupResponse joinGroup(@Valid @RequestBody JoinGroupRequest request) {
        return groupService.joinGroup(request);
    }
}