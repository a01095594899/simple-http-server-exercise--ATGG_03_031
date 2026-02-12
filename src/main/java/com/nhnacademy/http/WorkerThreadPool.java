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

import com.nhnacademy.http.channel.RequestChannel;

import java.util.Objects;
//요청을 처리할 워커 스레드들을 생성,관리,종료하는 스레드 풀 관리자 클래스
//1. 스레드 개수 관리, 2. 공통 작업 채널 공유
public class WorkerThreadPool {
    private final int poolSize;

    private final static int DEFAULT_POOL_SIZE=5;

    private final Thread[] workerThreads;
    private final RequestChannel requestChannel;

    public WorkerThreadPool(RequestChannel requestChannel){
        this(DEFAULT_POOL_SIZE, requestChannel);
    }
    public WorkerThreadPool(int poolSize, RequestChannel requestChannel) {
        //TODO#1 poolSize <1 다면 IllegalArgumentException이 발생합니다. 적절히 ErrorMessage를 작성하세요
        if(poolSize<1)throw new IllegalArgumentException("poolsize는 1 이상 이어야함");
        //TODO#2 requestChannel null check. 적절히 ErrorMessage를 작성하세요
        if(requestChannel==null) throw new IllegalArgumentException("requestChannel이 비어있음");
        //TODO#3 pooSize, requestChannel 초기화
        this.poolSize = poolSize;
        this.requestChannel = requestChannel;

        //TODO#4 requestChannel을 이용하여 httpRequestHandler 객체를 생성 합니다.
        HttpRequestHandler httpRequestHandler = new HttpRequestHandler(requestChannel); //공유 큐를 사용하는 HttpRequestHandler객체 생성,큐에서 소켓을 꺼내 처리

        //TODO#5 workerThreads를 초기화 합니다. poolSize 만큼 Thread를 생성 합니다.
        workerThreads = new Thread[poolSize];

        for(int i=0; i<poolSize; i++){
            //TODO#6 workerThread 생성및 이름 설정 :  thread-1,thread-2, thread-3 ...
            workerThreads[i] = new Thread(httpRequestHandler);  //같은 httpRequestHandler 객체를 모든 스레드가 공유
            workerThreads[i].setName("thread-"+(i+1));
        }
    }
    public synchronized void start(){
        //TODO#7 workerThreads에 초가화된 모든 Thread를 start 합니다.
        for(Thread thread:workerThreads){   //스레드풀에 생성해둔 모든 워커 스레드를 실제 실행
            thread.start(); //각각 독립적인 스레드 생성후 HttpRequestHandler.run() 실행
        }
    }

    public synchronized void stop(){

        /*TODO#8 interrupt()를 실행해서 thread를 종료 합니다.
            - thread가 종료되는 과정에서 동기화 되어야 합니다.
         */
        for(Thread thread:workerThreads){
            if(!Objects.isNull(thread) && thread.isAlive()){
                thread.interrupt();
            }
        }


        //TODO#9 join()를 호출해서 모든 thread가 종료될 떄 까지 대기 합니다.
        for(Thread thread:workerThreads){
            try {
                thread.join();  //해당 스레드가 완전히 종료될 때까지 현재 스레드를 블로킹함.(스레드 살아있음=기다림 / 스레드 종료=다음 코드 실행) 조인은 예외 자동 처리
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
