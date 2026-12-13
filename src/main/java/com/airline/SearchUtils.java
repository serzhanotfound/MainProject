package com.airline;

import java.util.List;
import java.util.function.Function;

public class SearchUtils {
    public static <T> T findByNumber(List <T> items, String number, Function<T, String> numberGetter){
        for(T item : items){
            String itemNumber = numberGetter.apply(item);
            
            if(itemNumber.equalsIgnoreCase(number)){
                return item;
            }
        }

        return null;
    }
}
