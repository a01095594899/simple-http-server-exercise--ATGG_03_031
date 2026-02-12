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
import java.util.Objects;

@Slf4j
public class SimpleHttpServer {

    private final int port;
    private static final int DEFAULT_PORT=8080;
    private final ServerSocket serverSocket;

    //TODO#1 CRLF를 선언합니다. CRLF는 Carriage Return (CR) 와 Line Feed (LF)를 의미하며, HTTP 프로토콜에서 줄 바꿈을 나타내기 위해 사용됩니다. 이는 \r\n으로 표현됩니다.
    private static final String CRLF="\r\n";

    public SimpleHttpServer(){
        //TODO#2 기본 port는 DEFAULT_PORT을 사용합니다.
        this(DEFAULT_PORT);
    }

    public SimpleHttpServer(int port) {
        //TODO#3 port range <=0 IllegalArgumentException 예외가 발생 합니다. 적절한 Error Message를 작성해주세요.
        if(port<=0) throw new IllegalArgumentException(String.format("포트번호는 음수 x"));
        this.port=port;


        //TODO#4 serverSocket을 초기화 합니다.
        try {
            serverSocket = new ServerSocket(this.port);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void start() throws IOException {

        while(true){

            try(
                //TODO#5 client가 연결될 때 까지 대기 합니다.
                Socket client = serverSocket.accept();  //try 끝나면 close()

                //TODO#6 입출력을 위해서  Reader, Writer를 선언 합니다.
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(client.getInputStream())); //try 끝나면 close()
                BufferedWriter bufferedWriter = new BufferedWriter(new OutputStreamWriter(client.getOutputStream()));   //try 끝나면 close()
            ) {

                StringBuilder requestBuilder = new StringBuilder(); //문자열을 효율적으로 이어붙이기 위해 쓰는 가변 문자열
                log.debug("------HTTP-REQUEST_start()");

                //무한루프 돌면서 HTTP요청의 헤더 부분을 한줄씩 읽다가, 빈 줄시 종료
                while (true) {
                    String line = bufferedReader.readLine();
                    //TODO#7  requestBuilder에 append 합니다.
                    requestBuilder.append(line);    //요청 전체를 누적 저장(헤더까지만 읽음, 바디는 안읽음)
                    log.debug("{}", line);

                    //TODO#8 종료 조건 null or size==0
                    if(line==null || line.length()==0){
                        break;
                    }
                }
                log.debug("------HTTP-REQUEST_end()");

                //TODO#9 clinet에 응답할 html을 작성합니다.
                /*
                    <html>
                        <body>
                            <h1>hello hava</h1>
                        </body>
                    </html>
                */

                StringBuilder responseBody = new StringBuilder();   //응답 바디
                responseBody.append("<html>");
                //html tag를 추가하세요.
                responseBody.append("<body>");
                responseBody.append("<h1>hello hava</h1>");
                responseBody.append("</body>");
                responseBody.append("</html>");

                StringBuilder responseHeader = new StringBuilder();

                //TODO#10 HTTP/1.0 200 OK
                responseHeader.append(String.format("HTTP/1.0 200 OK%s",CRLF)); //응답 헤더

                responseHeader.append(String.format("Server: HTTP server/0.1%s",CRLF));

                //TODO#11 Content-type: text/html; charset=UTF-8"
                responseHeader.append(String.format("Content-type: text/html; charset=UTF-8%s",CRLF));


                //TODO#12  Connection: close 헤더를 사용하면 해당 요청 후에 연결이 닫히게 된다.
                responseHeader.append(String.format("Connection: close%s",CRLF));

                //TODO#13 responseBody의  Content-Length를 설정 합니다.
                responseHeader.append(String.format("Content-Length: %d%s",responseBody.toString().getBytes().length,CRLF));

                //TODO#14 write Response Header
                bufferedWriter.write(responseHeader.toString());    //BuffredeWriter 내부 버퍼에 저장  순서 중요, 상태라인 -> 헤더들 -> 빈줄 -> 바디

                //TODO#15 write Response Body
                bufferedWriter.write(responseBody.toString());

                //TODO#16 buffer에 등록된 Response (header, body) flush 합니다.(socket을 통해서 clent에 응답 합니다.)
                bufferedWriter.flush();     //버퍼에 있던 데이터 실제 소켓으로 밀어넣음

                log.debug("header:{}",responseHeader);
                log.debug("body:{}",responseBody);

            }catch (IOException e){
                log.error("socket error : {}",e);
            }
        }//end while
    }//end start
}
