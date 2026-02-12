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
import java.net.Socket;
import java.security.cert.CRL;
import java.util.LinkedList;
import java.util.Objects;
import java.util.Queue;

//요청 큐 관리-> 큐에 들어온 소켓(클라이언트 연결)을 하나씩 꺼내 HTTP 요청을 처리하는 워커 스레드 클래스
@Slf4j
public class HttpRequestHandler implements Runnable {

    private final Queue<Socket> requestQueue;
    private final int MAX_QUEUE_SIZE=10;

    private static final String CRLF="\r\n";

    public HttpRequestHandler() {
        //TODO#1 requestQueue를 초기화 합니다. Java에서 Queue의 구현체인 LinkedList를 사용 합니다.
        requestQueue = new LinkedList<>();
    }

    //1.큐가 최대 크기라면 생산자는 wait() 한다
    //2.큐에 공간이 생기면 client를 큐에 추가한다
    //3.큐 상태가 변경되었음을 notifyAll()로 알린다.
    public synchronized void addRequest(Socket client){

        /* TODO#2 queueSize >= MAX_QUEUE_SIZE 대기 합니다.
            즉 queue에 데이터가 소비될 때 까지 client Socket을 Queue에 등록하는 작업을 대기 합니다.
        */
        while(requestQueue.size()>=MAX_QUEUE_SIZE){     //큐가 꽉차 있으면 등록 대기
            try {
                wait();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }


        //TODO#3 requestQueue에 client를 추가 합니다.
        requestQueue.add(client);   //Socket 객체가 큐에 들어감(링크드리스트), 소켓1개=클라이언트 1개 연결 -> 이 연결을 처리하는 것이 하나의 작업

        //TODO#4 대기하고 있는 Thread를 깨웁니다.
        notifyAll();    //자고있는 스레드들 깨움(작업 들어왔다고)
    }

    //큐가 비어있으면 대기하고, 전체 Thread를 깨우고, 요청 큐에서 1개 꺼내서 반환함
    public synchronized Socket getRequest(){

        //TODO#5 requestQueue가 비어 있다면 대기 합니다.
        while (requestQueue.isEmpty()){
            try {
                wait();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
        //TODO#6 대기하고 있는 Thread를 깨우고, requestQueue에서 client를 반환 합니다.
        notifyAll();
        return requestQueue.poll(); //큐애서 하나 꺼내서 반환
    }

    //getRequest를 호출해 요청 큐에서 클라이언트 1개 얻고,StringBuilder를 사용해 가변 객체 생성해서 헤더와 바디 구조를 구현하고,클라이언트 종료
    @Override
    public void run() {

        while(true) {
            //TODO#7 getRequest()를 호출하여 client를 requestQueue로 부터 얻습니다., requestQueue가 비어있다면 대기 합니다.
            Socket client = getRequest();   //getRequest 안에 대기 들어감

            //TODO#8 다음과 같은 message가 응답되도록 구현 합니다. exercise-step2를 참고하세요
            //<html><body><h1>{threadA}:hello java</h1></body></html>
            //<html><body><h1>{threadB}:hello java</h1></body></html>
            StringBuilder requestBuilder=new StringBuilder();
            try(BufferedReader bufferedReader=new BufferedReader(new InputStreamReader(client.getInputStream()));
                BufferedWriter bufferedWriter=new BufferedWriter(new OutputStreamWriter(client.getOutputStream()));
            ){
                while(true){
                    String line=bufferedReader.readLine();
                    requestBuilder.append(line);
                    log.debug("line:{}",line);
                    if(Objects.isNull(line)||line.length()==0){
                        break;
                    }
                }

                StringBuilder responseBody=new StringBuilder();
                responseBody.append("<html>");
                responseBody.append("<body>");
                responseBody.append(String.format("<h1>{%s}:hello java</h1>",Thread.currentThread().getName()));
                responseBody.append("</body>");
                responseBody.append("</html>");

                StringBuilder responseHeader=new StringBuilder();

                responseHeader.append(String.format("HTTP/1.0 200 OK%s", CRLF));
                responseHeader.append(String.format("Server: HTTP server/0.1%s", CRLF));
                responseHeader.append(String.format("Content-type: text/html; charset=%s%s", "UTF-8", CRLF));
                responseHeader.append(String.format("Connection: Closed%s", CRLF));
                responseHeader.append(String.format("Content-Length:%d %s%s", responseBody.length(), CRLF, CRLF));

                bufferedWriter.write(responseHeader.toString());
                bufferedWriter.write(responseBody.toString());
                bufferedWriter.flush();

            }catch (IOException e){
                log.error("server error:{}",e);
            }finally{
                try{
                    client.close();
                }catch (IOException e){
                    throw new RuntimeException(e);
                }
            }
        }
    }
}
