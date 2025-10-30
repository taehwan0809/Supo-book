# 📘 수포북 (Math Formula Helper)

수학 공식을 보다 쉽게 정리하고 기억할 수 있도록 만든 간단한 공식 관리 프로그램입니다.  
공식 이름, 내용, 설명을 저장하고 조회할 수 있으며, 수학에 어려움을 느끼는 학생들에게 도움이 되도록 제작하였습니다.

---

## ✨ 주요 기능
| 기능 | 설명 |
|---|---|
| 공식 등록하기 | 공식 이름, 수식, 설명, 분야를 입력하여 저장 |
| 공식 목록 보기 | 저장된 모든 공식을 조회 |
| 공식 검색하기 | 키워드로 특정 공식을 빠르게 찾기 |

---

## 🧱 데이터베이스 구조 (Oracle)

### 1) CATEGORY 테이블
수학 공식을 **분야별로 구분**하기 위한 테이블입니다.

| 필드 | 타입 | 설명 |
|---|---|---|
| CATEGORY_ID | NUMBER (PK) | 고유 번호 (자동 증가) |
| CATEGORY_NAME | VARCHAR2(50) | 분야명 (예: 대수, 기하, 수열 등) |

### 2) FORMULA 테이블
저장되는 **수학 공식 정보**를 담고 있습니다.

| 필드 | 타입 | 설명 |
|---|---|---|
| FORMULA_ID | NUMBER (PK) | 고유 번호 (자동 증가) |
| NAME | VARCHAR2(100) | 공식 이름 |
| EXPRESSION | VARCHAR2(500) | 수식 표현 |
| DESCRIPTION | VARCHAR2(1000) | 공식 설명 |
| CATEGORY_ID | NUMBER (FK) | 소속 분야 |
| CREATED_AT | DATE | 생성 날짜 |

---

## 🗄️ DB 생성 SQL (db_init.sql)
아래 SQL을 SQL Developer 또는 SQL*Plus에 그대로 실행하면 DB가 생성됩니다.

```sql
-- CATEGORY
CREATE TABLE CATEGORY (
  CATEGORY_ID NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  CATEGORY_NAME VARCHAR2(50) UNIQUE NOT NULL
);

-- FORMULA
CREATE TABLE FORMULA (
  FORMULA_ID NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  NAME VARCHAR2(100) UNIQUE NOT NULL,
  EXPRESSION VARCHAR2(500) NOT NULL,
  DESCRIPTION VARCHAR2(1000),
  CATEGORY_ID NUMBER NOT NULL,
  CREATED_AT DATE DEFAULT SYSDATE NOT NULL,
  UPDATED_AT DATE,
  CONSTRAINT FK_FORMULA_CATEGORY FOREIGN KEY (CATEGORY_ID)
    REFERENCES CATEGORY(CATEGORY_ID)
);

-- 기본 데이터
INSERT INTO CATEGORY (CATEGORY_NAME) VALUES ('대수');
INSERT INTO CATEGORY (CATEGORY_NAME) VALUES ('수열');
INSERT INTO CATEGORY (CATEGORY_NAME) VALUES ('기하');
INSERT INTO CATEGORY (CATEGORY_NAME) VALUES ('삼각');
INSERT INTO CATEGORY (CATEGORY_NAME) VALUES ('통계');

COMMIT; 

🔧 실행 방법

Oracle Database XE 설치 & 실행

SQL Developer에서 위 SQL 실행

Java 프로젝트에서 DB 연결 정보 수정

String url = "jdbc:oracle:thin:@localhost:1521/XEPDB1";
String user = "system"; // 또는 FORMULA_USER
String pass = "비밀번호";


Main.java 실행 → 프로그램 시작