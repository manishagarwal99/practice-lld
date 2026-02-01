package org.example.stream;

import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class Practice {

    public static void main(String[] args) {

        // Question 1: Given a list of integers, find the k most frequent elements.
        List<Integer> numbers = List.of(1, 1, 1, 2, 2, 3, 3, 3, 3, 4, 5, 5, 5, 5, 5);
        int k = 2;
//
//        Set<Map.Entry<Integer, Long>> collect = numbers.stream().collect(Collectors.groupingBy(n -> n, Collectors.counting()))
//            .entrySet()
//            .stream()
//            .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
//            .limit(2)
//            .collect(Collectors.toSet());

        numbers.stream().collect(Collectors.groupingBy(n-> n, Collectors.counting()))
            .entrySet().stream().sorted((a,b) -> b.getValue().compareTo(a.getValue()))
            .limit(2)
            .collect(Collectors.toSet());

//        List<String> strings = List.of("apple", "banana", "cherry");
//
//        strings.stream()
//            .collect(Collectors.toMap(x -> x, String::length))
//            .forEach((x, y)-> System.out.println(x+" "+ y));


        //    list of numbers given -> arrange them in decreasing order of frequency. if tie-> increasing order of value
//        List<Integer> numbers = List.of(1, 1, 1, 2, 2, 3, 3, 3, 3, 4, 5, 5, 5, 5, 5);
// 
//        numbers.stream()
//            .collect(Collectors.groupingBy(n -> n, Collectors.counting()))
//            .entrySet()
//            .stream()
//            .sorted(
//                Comparator.<Map.Entry<Integer, Long>>comparingLong(e -> -e.getValue())  // decreasing frequency
//                    .thenComparing(Map.Entry::getKey)                                  // increasing value
//            )
//


        //    use stream to sort strings based on length
//        List<String> strings = List.of("apple", "banana", "cherry");
//
//        List<String> list = strings.stream()
//              .sorted(Comparator.comparingInt(String::length).reversed())
//              .toList();

    }
}
