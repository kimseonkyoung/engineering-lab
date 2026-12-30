# 실험 제목 / Experiment Title

- 날짜 / Date: YYYY-MM-DD
- 출처 / Source: (책·장·절, 강의 등 / book, chapter, section, course)

## Environment

| 항목 | 값 |
|---|---|
| JDK | (예: 17.0.x, Temurin) |
| OS | |
| CPU 코어 수 / cores | |
| 실행 장소 / Where | 회사 / 집 |
| 설정값 / Settings | **늘 적는다.** GC, JVM 옵션, 라이브러리 버전 등 |
| 잰 코드의 커밋 / Commit | **늘 적는다.** 다른 저장소의 도구를 썼으면 그 커밋도 |
| 모델 / Model | 모델을 썼으면 **늘 적는다.** 이름, 크기, 양자화, 실행 도구 버전 |

## Question

무엇이 궁금한가? / What do I want to know?

## Hypothesis

어떻게 동작할 것이라 예상하는가? 왜 그렇게 예상하는가?
What do I expect to happen, and why?

## Experiment

어떻게 확인했는가? 실행 명령과 바꿔 본 조건을 적는다.
How did I test it? Include the run command and what I varied.

### 기본 실행 / Basic
원리가 드러나는 최소 코드. 가설이 산수로 나와야 한다.

```bash
java Example.java
```

### 심화 실행 / Push & break
같은 코드에서 경계를 밀거나 일부러 깨뜨린 조건. 시간이 남으면.

### 실무 연결 / In practice
이 원리가 라이브러리·회사 코드에서 어떤 이름으로 나타나는가. 한 단락. 커지면 별도 실험.

## Result

지표는 질문에 맞는 것만 고른다: 성공률 / 처리량과 p95·p99 / 최대 메모리 / 성공 1건당 전력량(J) / 재시도·복구 시간.

실제로 무엇이 관찰되었는가? 출력은 가공하지 않고 붙인다.
What did I actually observe? Paste raw output.

```
```

## What I learned

예상과 무엇이 같고 달랐는가? 다른 부분은 왜 달랐는가?
What matched or differed from my expectation, and why?

## Hand over

다른 자리에 넘길 것을 한 줄씩 적는다. 없으면 "없음". / One line each; write "none" if empty.

- 실습에 넘길 값 / To the build:
- 연구에 넘길 질문 / To the research:
- 다음 실험 / Next experiment (BACKLOG.md로 옮겨도 된다 / may move to BACKLOG.md):
