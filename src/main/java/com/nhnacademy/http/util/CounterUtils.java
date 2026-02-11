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

package com.nhnacademy.http.util;

import com.nhnacademy.http.context.Context;
import com.nhnacademy.http.context.ContextHolder;

public class CounterUtils {

    public final static String CONTEXT_COUNTER_NAME="Global-Counter";   //컨텍스트(Map)에서 카운터를 꺼낼때 쓰는 키 이름(맵 안에 Global-Counter라는 이름으로 숫자가 저장됨)
    private CounterUtils(){}        //new CounterUtils()로 객체 생성 못하게 막음(전부 static메서드/상수로 쓰는 유틸 클래스라는 의미)

    //컨텍스트에서 Global-Counter 값을 꺼내서 1증가->증가된 값을 다시 저장->그 값을 반환
    public static long increaseAndGet(){
        /* TODO#6 context에 등록된 CONTEXT_COUNTER_NAME 값을 +1 증가시키고 증가된 값을 반환 합니다.
         - context에 증가된 값을 저장 합니다.
         - increaseAndGet() method는 동기화 처리 되어야 합니다.
        */
        Context context=ContextHolder.getApplicationContext();  //서버 전체(전역)에서 공유하는 ApplicationContext 가져옴
        long count=(long) context.getAttribute(CONTEXT_COUNTER_NAME);   //컨텍스트에서 Global-Counter 키에 해당하는 값 꺼냄(꺼낸값은 Object라서 (long)으로 캐스팅해서 count에 담아야함)
        context.setAttribute(CONTEXT_COUNTER_NAME,++count);     //최종적으로 증가된 카운터 값 반환
        return count;
    }
}
