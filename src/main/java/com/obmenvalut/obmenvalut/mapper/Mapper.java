package com.obmenvalut.obmenvalut.mapper;


// F - from, T - to
public interface Mapper<F, T> {

    T mapFrom(F object);

}
