/*
 * +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
 * + Copyright 2024. NHN Academy Corp. All rights reserved.
 * + * While every precaution has been taken in the preparation of this resource,  assumes no
 * + responsibility for errors or omissions, or for damages resulting from the use of the information
 * + contained herein
 * + No part of this resource may be reproduced, stored in a retrieval system, or transmitted, in any
 * + form or by any means, electronic, mechanical, photocopying, recording, or otherwise, without the
 * + prior written permission.
 * +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
 */

package com.nhnacademy.http.context;

import com.nhnacademy.http.context.exception.ObjectNotFoundException;

import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

//TODO#2 - Context를 구현합니다.
//Context에는 객체를 생성 후 등록 / 삭제 할 수 있습니다. 즉 공유할 수 있는 환경 입니다.
public class ApplicationContext  implements Context {
    ConcurrentMap<String, Object> objectMap;    //key:String(이름), value:Object(아무 객체나 가능), ConcurrentMap:여러 스레드가 동시 접근해도 안전(멀티 스레드)

    public ApplicationContext() {
        this.objectMap = new ConcurrentHashMap<>(); //공용 저장소 초기화
    }


    //1.name이 빈 문자열인지 검사 /2.object가 null인지 검사/3.map에 저장
    @Override
    public void setAttribute(String name, Object object) {
        if(Objects.isNull(name)||name.length()==0) throw new IllegalArgumentException(name);    //1
        if(Objects.isNull(object)) throw new IllegalArgumentException("value null");        //2
        objectMap.put(name, object);        //3
    }

    @Override
    public void removeAttribute(String name) {
        if(Objects.isNull(name)||name.length()==0) throw new IllegalArgumentException(name);
        objectMap.remove(name);     //이름으로 저장된 객체 삭제
    }

    @Override
    public Object getAttribute(String name) {       //꺼내기
        if(Objects.isNull(name)||name.length()==0) throw new IllegalArgumentException(name);
        Object object=objectMap.get(name);
        if(Objects.isNull(object))throw new ObjectNotFoundException(name);  //없으면 null 반환이 아니라 예외 던짐
        return object;
    }
}
