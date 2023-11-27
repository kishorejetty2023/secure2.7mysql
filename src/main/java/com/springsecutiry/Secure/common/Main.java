package com.springsecutiry.Secure.common;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
 
class Main
{
    public static void main(String[] args)
    {
        String str = "A";
 
        List<String> list = Stream.of(str.split(","))
                                .collect(Collectors.toList());
 
        System.out.println(list);        // [A, B, C, D]
    }
}