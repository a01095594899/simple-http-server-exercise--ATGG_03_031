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

//TODO#3 - Context에 접근할 수 있도록 ContextHolder를 Singleton 구현 합니다.
//즉 Context가 web server 내에서 공유 됩니다.

//ApplicationContext를 서버 전체에서 하나만  공유하게 만듦
public class ContextHolder {    //ApplicationContext의 단일 인스턴스에 접근하는 통로(웹 서버 전역 공유 컨텍스트 보장)
    private static final Context context = new ApplicationContext();    //static: 클래스 로딩시 1번만 생성, final:다른 객체로 바뀌지않음, 타입:Context(인터페이스), 서버가 살아있는동안 ApplicationContext는 하나만 존재
    private ContextHolder(){}   //필요 이유: 모든 맴버가 static, 상태도 static, 인스턴스 생성 필요없음, 인스턴스화 금지
    public static synchronized ApplicationContext getApplicationContext() {     //이미 만들어진 static final 객체를 그냥 반환함,내부 상태 변경 없음 -> synchronized(싱글톤 접근이니까 안전하게 하자)
        return (ApplicationContext) context;    //(인터페이스 타입) context , 현재 변수타입: Context, 실제 객체 타입: ApplicationContext, 자바는 참조타입 기준으로 봄,메서드 시그니처는 ApplicationContext를 반환해야 하므로 다운캐스팅
    }
}
