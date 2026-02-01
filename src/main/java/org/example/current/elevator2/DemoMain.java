package org.example.current.elevator2;

public class DemoMain {
    //https://medium.com/@vrindag/elevator-system-low-level-design-ba0a192ccc3a


    //Entities:

    //Button:
    // - type: BUTTON_TYPE(UP, DOWN, OPEN_DOOR, CLOSE_DOOR, EMERGENCY_STOP, FAN, LIGHT, 1, 2, 3, 4, 5)
    // - isSelected: boolean

    //Panel:
    // - buttons: List<Buttons>

    //FloorPanel:
    // - upButton: Button(BUTTON_TYPE.UP)
    // - downButton: Button(BUTTON_TYPE.DOWN)

    //Floor:
    // - id: int
    // - panel: FloorPanel

    //Elevator
    // - id: int
    // - state: STATE (IDLE, MOVING, UNDER_MAINTENANCE)
    // - direction: DIRECTION (UP, DOWN, IDLE)
    // - panel: Panel
    // - capacity: int
    // - currentFloor: Floor

    //ElevatorSystem:
    // - elevators: List<Elevators>
    // - floors: List<Floor>

    //flows
    //1. admin sets the elevators and floors to the system

    //2. person is at a floor.
    // calls a lift to go up/down
    // the nearest lift comes
    // person enters the lift and lift checks its capacity
    // if capacity not ok -> lift gives error and does not move
    // if capacity is ok -> moves forward
    //

}
