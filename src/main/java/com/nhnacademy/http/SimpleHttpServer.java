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

package com.nhnacademy.http;

import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicLong;

//TCP 연결을 수락하고, 요청을 2개의 워커 스레드에게 분배하는 서버 메인 클래스
@Slf4j
public class SimpleHttpServer {

    private final int port;
    private static final int DEFAULT_PORT=8080;

    private final AtomicLong atomicCounter;

    public SimpleHttpServer(){
        this(DEFAULT_PORT);
    }
    public SimpleHttpServer(int port) {
        //TODO#9 port <=0 이면 IllegalArgumentException 발생합니다. 적절한 Error Message를 작성하세요.
        if(port<=0) throw new IllegalArgumentException("포트번호는 양수이어야함");
        //TODO#10 port와 atomicCounter를 초기화 합니다.
        this.port = port;
        atomicCounter = new AtomicLong();
    }

    public void start(){
        try(ServerSocket serverSocket = new ServerSocket(port);){   //1.서버 포트 오픈

            HttpRequestHandler httpRequestHandlerA = new HttpRequestHandler();  //2.워커 스레드 생성
            HttpRequestHandler httpRequestHandlerB = new HttpRequestHandler();

            //TODO#11 threadA를 생성하고 시작 합니다. thread-name : threadA 설정 합니다.
            Thread threadA = new Thread(httpRequestHandlerA);
            threadA.setName("threadA");
            threadA.start();

            //TODO#12 threadB를 생성하고 시작 합니다. thread-name: threadB 설정 합니다.
            Thread threadB = new Thread(httpRequestHandlerB);
            threadB.setName("threadB");
            threadB.start();

            while(true){
                Socket client = serverSocket.accept();  //3.TCP 연결 수락
                /*TODO#13 count값이 짝수이면 httpRequestHandlerA에 client를 추가 합니다.
                          count값이 홀수라면 httpRequestHandlerB에 clinet를 추가 합니다.
                */
                //4.요청 분배
                long count=atomicCounter.incrementAndGet(); //동시성 환경에서 안전하게 카운트 1증가, 증가된 값 반환
                if(count%2==0){
                    httpRequestHandlerA.addRequest(client);
                }else {
                    httpRequestHandlerB.addRequest(client);
                }

            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
