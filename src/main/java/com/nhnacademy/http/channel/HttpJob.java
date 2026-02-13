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

package com.nhnacademy.http.channel;

import com.nhnacademy.http.context.Context;
import com.nhnacademy.http.context.ContextHolder;
import com.nhnacademy.http.context.exception.ObjectNotFoundException;
import com.nhnacademy.http.request.HttpRequest;
import com.nhnacademy.http.request.HttpRequestImpl;
import com.nhnacademy.http.response.HttpResponse;
import com.nhnacademy.http.response.HttpResponseImpl;
import com.nhnacademy.http.service.HttpService;
import com.nhnacademy.http.service.IndexHttpService;
import com.nhnacademy.http.service.InfoHttpService;
import com.nhnacademy.http.util.ResponseUtils;
import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.net.Socket;
import java.net.URL;
import java.util.Objects;

//손님(클라이언트) 1명 들어오면, 주문서(HTTP 요청) 읽고, 메뉴(서비스) 골라서, 음식(응답) 만들어 주고, 손님 보내는(소켓 닫는) 역할
@Slf4j
public class HttpJob implements Executable {    //클라이언트 한명이 보내온 HTTP 요청 1건을 처리하는 작업단위

    private final HttpRequest httpRequest;
    private final HttpResponse httpResponse;

    private final Socket client;

    //주문서/응답지를 만듦
    public HttpJob(Socket client) {
        this.httpRequest = new HttpRequestImpl(client); //클라이언트가 보낸 요청을 소켓에서 읽어서 파싱함(요청 읽기 준비 OK)
        this.httpResponse = new HttpResponseImpl(client);   //나중에 응답을 소켓으로 써줄 도구 준비(응답 쓰기 준비 OK)
        this.client = client;
    }

    public HttpRequest getHttpRequest() {
        return httpRequest;
    }

    //요청 파싱->서비스 선택->서비스 실행-> 소켓 종료
    @Override
    public void execute(){

        //요청이 뭐였는지 로그 찍고 시작
        log.debug("method:{}", httpRequest.getMethod());
        log.debug("uri:{}", httpRequest.getRequestURI());
        log.debug("clinet-closed:{}",client.isClosed());

        HttpService httpService = null;
        Context context = ContextHolder.getApplicationContext();    //URI->서비스 객체가 들어있는 지도

        //TODO#7 requestURI()을 이용해서 Context에 등록된 HttpService를 실행 합니다.
        //404에 대해서 대응할 수 있도록 코드를 작성 합니다.
        if(!ResponseUtils.isExist(httpRequest.getRequestURI())){    //요청한 URI가 실제 존재하냐
            httpService=(HttpService) context.getAttribute(ResponseUtils.DEFAULT_404);      //못 찾으면 무조건 404서비스로 보내서 처리 , getAttribute의 반환 타입이 Object -> 다운캐스팅
        }else {
            try {
                httpService=(HttpService) context.getAttribute(httpRequest.getRequestURI());    //존재하면 context에서 그 URI에 해당하는 서비스를 꺼내옴
            }catch (ObjectNotFoundException e){
                httpService=(HttpService) context.getAttribute(ResponseUtils.DEFAULT_404);
            }
        }

        //TODO#8 httpService.service() 호출 합니다. 호출시 예외 Method Not Allowd 관련 Exception이 발생하면 httpService에 MethodNotAllowdService 객채의 service() method를 호출 합니다.
        //405에 대응할 수 있도록 코드를 작성 합니다.
        try {
            httpService.service(httpRequest,httpResponse);  //요청 보고, 응답에다가 HTTP 응답을 써줌(헤더/바디)
        }catch (RuntimeException e){
            httpService=(HttpService) context.getAttribute(ResponseUtils.DEFAULT_405);  //Runtime예외가 나면 405서비스로 바꿔서 다시 처리
            httpService.service(httpRequest,httpResponse);
        }

        try {
            if(Objects.nonNull(client) && client.isConnected()) {   //클라이언트 소켓이 살아있으면 닫음(요청 1번 처리 끝났으니 연결 종료)
                client.close();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
