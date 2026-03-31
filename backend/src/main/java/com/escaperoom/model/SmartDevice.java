package com.escaperoom.model;

import com.escaperoom.enums.DeviceState;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "devices")
public class SmartDevice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String deviceType; // LIGHT, LOCK, SOUND, FOG

    @Enumerated(EnumType.STRING)
    private DeviceState state = DeviceState.OFF;

    private String metadata; // extra config e.g. sound file name, light color

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id")
    private Room room;

    public void turnOn() {
        this.state = DeviceState.ON;
    }

    public void turnOff() {
        this.state = DeviceState.OFF;
    }

    public void lock() {
        this.state = DeviceState.LOCKED;
    }

    public void unlock() {
        this.state = DeviceState.UNLOCKED;
    }

    public Long getId()            { return id; }
    public String getName()        { return name; }
    public String getDeviceType()  { return deviceType; }
    public DeviceState getState()  { return state; }
    public String getMetadata()    { return metadata; }
    public Room getRoom()          { return room; }

    public void setId(Long id)               { this.id = id; }
    public void setName(String name)         { this.name = name; }
    public void setDeviceType(String type)   { this.deviceType = type; }
    public void setState(DeviceState state)  { this.state = state; }
    public void setMetadata(String metadata) { this.metadata = metadata; }
    public void setRoom(Room room)           { this.room = room; }
}
