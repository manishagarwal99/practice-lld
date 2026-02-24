package org.example._14_employee_directory;

import java.util.List;

public class Main {
    public static void main(String[] args) {

    }

    class Employee{
        int id;
        Team team;
        long ctc;
    }

    class Team{
        int id;
        List<Employee> employees;
        Employee manager;
    }


}
