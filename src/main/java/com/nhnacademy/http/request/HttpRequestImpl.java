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

package com.nhnacademy.http.request;

import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

//소켓에서 요청읽기 /요청라인, 헤더 구분/첫 줄 파싱/쿼리 파싱/헤더 파싱(구조화된 데이터로 변환)
@Slf4j
public class HttpRequestImpl implements HttpRequest {
    /* TODO#2 HttpRequest를 구현 합니다.
     *  test/java/com/nhnacademy/http/request/HttpRequestImplTest TestCode를 실행하고 검증 합니다.
     */

    private final Socket client;

    private final Map<String,Object> headerMap = new HashMap<>();   //잡다한 저장소 (http 헤더,메서드, 경로 등)-> 키,값 한쌍 저장방식,키로 조회
    private final Map<String,Object> attributeMap = new HashMap<>();    //서버 내부 임시 붙이는 값 저장용
    private final static String KEY_HTTP_METHOD = "HTTP-METHOD";        //headerMap에 저장할때 쓰는 특수키(헤더키랑 안섞이려고)
    private final static String KEY_QUERY_PARAM_MAP = "HTTP-QUERY-PARAM-MAP";
    private final static String KEY_REQUEST_PATH="HTTP-REQUEST-PATH";
    private final static String HEADER_DELIMER=":"; //헤더줄을 : 기준 나누려는 구분자

    public HttpRequestImpl(Socket socket) { //소켓 저장, 즉시 initialize() 호출
        this.client = socket;
        initialize();
    }

    //실제 동작이 가능하도록 만드는 과정
    private void initialize() {

        try{    //소켓에서 들어오는 바이트를 문자로 변환(inputStreamReader) / 줄 단위로 읽기 위함(BufferedReader) 요청,요청 읽음
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(client.getInputStream()));

            while (true) {
                String line = bufferedReader.readLine();
                if(Objects.isNull(line)){   //클라이언트가 연결 끊거나, 입력 끝 -> 종료
                    break;
                }

                log.debug("line:{}", line);

                if (isFirstLine(line)) {    //get/post가 포함되면 첫 줄
                    parseHttpRequestInfo(line); //첫줄에서 메서드/경로/쿼리/파싱
                }else if (isEndLine(line)){ //빈 줄이면 헤더 끝
                    break;
                }else{
                    parseHeader(line);  //Host: value 같은 줄을 Map에 저장
                }
            }
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }

    }
    @Override
    public String getMethod() { //GET 반환
        return String.valueOf(headerMap.get(KEY_HTTP_METHOD));
    } //valueOf : String 객체로 변환
    @Override
    public String getParameter(String name) {       //name의 키값 반환
        return String.valueOf(getParameterMap().get(name));
    }

    @Override
    public Map<String, String> getParameterMap() {  //쿼리맵 반환
        return (Map<String, String>) headerMap.get(KEY_QUERY_PARAM_MAP);
    }

    @Override
    public String getHeader(String name) {  //헤더를 가져옴
        return String.valueOf(headerMap.get(name));
    }
    @Override
    public void setAttribute(String name, Object o) {
        attributeMap.put(name,o);
    }
    @Override
    public Object getAttribute(String name) {
        return attributeMap.get(name);
    }
    @Override
    public String getRequestURI() {     // /path 반환
        return String.valueOf(headerMap.get(KEY_REQUEST_PATH));
    }

    private boolean isFirstLine(String line){   //GET / POST가 첫 줄이면 true
        if( line.toUpperCase().indexOf("GET") > -1 || line.toUpperCase().indexOf("POST") > -1 ){
            return true;
        }
        return false;
    }

    private boolean isEndLine(String s){    //빈 줄이면 헤더 끝
        return Objects.isNull(s) || s.equals("") ? true : false;
    }//마지막 줄 비어있으면 true

    private void parseHeader(String s){ //Host: value 같은 줄을 Map에 저장
        String[] hStr = s.split(HEADER_DELIMER);
        String key = hStr[0].trim();
        String value = hStr[1].trim();

        if(Objects.nonNull(key) && key.length()>0) {
            headerMap.put(key, value);
        }
    }

    private void parseHttpRequestInfo(String s) {   //첫 줄에서 메서드, 경로, 쿼리 파싱
        String arr[] = s.split(" ");
        //http 메서드 파싱
        if (arr.length > 0) {
            headerMap.put(KEY_HTTP_METHOD, s.split(" ")[0]);    //HTTP 요청 라인에서 메서드 (파싱)추출->headerMap에 저장
        }
        //쿼리 파라미터 파싱
        if (arr.length > 2) {
            Map<String, String> queryMap = new HashMap<>();
            int questionIndex = arr[1].indexOf("?");    //arr[1]에서 쿼리 ? 시작위치 찾기
            String httpRequestPath;

            if(questionIndex>0){
                httpRequestPath = arr[1].substring(0, questionIndex);   //arr[1]에서 0부터 ?가 나오기 전 문자 잘라내서 가져옴
            }else{
                httpRequestPath = arr[1];
            }

            String queryString = arr[1].substring(questionIndex + 1, arr[1].length());  //?부터 arr[1]의 길이 전 까지 자름

            //queryMap
            if (Objects.nonNull(queryString) && !httpRequestPath.equals(queryString) ) {
                String qarr[] = queryString.split("&");
                for (String q : qarr) {
                    String key = q.split("=")[0];
                    String value = q.split("=")[1];
                    log.debug("key:{},value={}", key, value);
                    queryMap.put(key.trim(), value.trim());
                }
            }

            //path 설정
            headerMap.put(KEY_REQUEST_PATH, httpRequestPath);

            //queryMap 설정
            headerMap.put(KEY_QUERY_PARAM_MAP, queryMap);
        }
    }

}