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

import com.nhnacademy.http.channel.HttpJob;
import com.nhnacademy.http.channel.RequestChannel;
import com.nhnacademy.http.context.Context;
import com.nhnacademy.http.context.ContextHolder;
import com.nhnacademy.http.service.IndexHttpService;
import com.nhnacademy.http.service.InfoHttpService;
import com.nhnacademy.http.service.MethodNotAllowedService;
import com.nhnacademy.http.service.NotFoundHttpService;
import com.nhnacademy.http.util.CounterUtils;
import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;


@Slf4j
public class SimpleHttpServer {

    private final int port;
    private static final int DEFAULT_PORT=8080;

    private final RequestChannel requestChannel;

    public SimpleHttpServer(){
        this(DEFAULT_PORT);
    }
    private WorkerThreadPool workerThreadPool;

    public SimpleHttpServer(int port) {
        if(port<=0){
            throw new IllegalArgumentException(String.format("Invalid Port:%d",port));
        }
        this.port = port;
        //RequestChannel() 초기화 합니다.
        requestChannel = new RequestChannel();  //요청 대기열(큐) 생성, 워커스레드가 여기서 꺼내 처리함(메인스레드가 accept한 소켓을 HttpJob으로 감싸 여기에 넣음)

        //workerThreadPool 초기화 합니다.
        workerThreadPool = new WorkerThreadPool(requestChannel);    //워커 스레드 풀, 내부 워커들이 같은 requestChannel을 공유, 워커들은 채널에서 계속 일거리(HttpJob)을 꺼내 처리할수있음(대기줄에서 손님을 꺼내 처리하는 직원들)

        /*TODO#4 Context에 HttpService Object 등록
          - ex)  context.setAttribute("/index.html",new IndexHttpService());
          - index.html, info.html, 404.html, 405.html 을 등록 합니다.
        */
        //ApplicationContext에 HttpService 등록(라우팅 테이블)(요청 URI에 맞는 서비스를 찾는 지도)
        Context context = ContextHolder.getApplicationContext();
        context.setAttribute("/index.html",new IndexHttpService());//라우팅 등록, /index.html 요청이 들어오면 IndexHttpService 객체로 처리하라고 등록 (행동은 처리)
        context.setAttribute("/info.html",new InfoHttpService());
        context.setAttribute("/404.html",new NotFoundHttpService());
        context.setAttribute("/405.html",new MethodNotAllowedService());

        /*TODO#5 Counter 구현을 위해서 CounterUtils.CONTEXT_COUNTER_NAME 으로, 0l 을 context에 등록 합니다.
         */
        context.setAttribute(CounterUtils.CONTEXT_COUNTER_NAME,0l); //Counter 초기값 등록(요청수/접속 수 같은 전역 카운터를 위한 초기값)    (숫자는 초기화)


    }

    public void start(){
        //workerThreadPool을 시작 합니다.
        workerThreadPool.start();   //풀 시작(requestChannel에서 take()로 작업 꺼내기->HttpJob 처리하기(요청파싱->서비스 찾기->응답 쓰기))

        try(ServerSocket serverSocket = new ServerSocket(8080);){
            while(true){
                Socket client = serverSocket.accept();      //연결 받기(메인 스레드는 HTTP 처리 x , 연결 받아서 큐에 던지고 끝 O)
                requestChannel.addHttpJob(new HttpJob(client)); //그 소켓을 HttpJob으로 감싸서 requestChannel에 넣기
            }
        }catch (IOException e){
            log.error("server error:{}",e);
        }
    }
}