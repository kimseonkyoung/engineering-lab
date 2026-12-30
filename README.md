# engineering-lab

Java, Spring, Netty, Database, CS, AI Systems를 공부하면서 작은 실험과 관찰 결과를 누적하는 개인 학습용 레포입니다.
A personal learning repo for accumulating small experiments and observations while studying Java, Spring, Netty, databases, CS, and AI systems.

완성된 프로젝트가 아니라 **작은 실험과 검증 기록을 쌓는 공간**입니다.
This is not a finished project — it is **a place to collect small experiments and verification notes**.

## 디렉터리 / Directories

| 디렉터리 | 역할 | Purpose |
|---|---|---|
| `java/` | Java 언어, JVM, 동시성 API의 실제 동작 | Java language, JVM, concurrency APIs in practice |
| `spring/` | Spring / Spring Boot 동작 방식 | How Spring / Spring Boot works |
| `netty/` | Netty, 네트워크 I/O, 이벤트 루프 | Netty, network I/O, event loops |
| `database/` | SQL, 인덱스, 트랜잭션 | SQL, indexes, transactions |
| `ai/` | LLM, 에이전트, 추론/서빙 | LLMs, agents, inference/serving |
| `harness/` | 에이전트 하네스를 재는 실험대 (하네스 자체는 별도 저장소) | Test bench measuring agent harnesses (the harness itself lives elsewhere) |
| `cs/` | 운영체제, 네트워크, 자료구조/알고리즘 개념 | OS, networking, data structures/algorithms concepts |

### 경계 규칙 / Boundary rule

- **개념**을 확인하는 실험은 `cs/`, **자바 API나 JVM의 실제 동작**을 확인하는 실험은 `java/`에 둡니다.
  Experiments that verify a *concept* go in `cs/`; experiments that verify *how a Java API or the JVM actually behaves* go in `java/`.
  - 예: 세마포어로 동시 실행 수 제한 → `cs/` / `Semaphore`의 fair 옵션이 처리량에 주는 영향 → `java/`
- 네트워크도 같습니다: TCP 개념은 `cs/`, Netty 동작은 `netty/`.
  Same for networking: TCP concepts in `cs/`, Netty behavior in `netty/`.

## 실험 단위 / Experiment unit

실험 하나 = 폴더 하나. 폴더 이름은 날짜가 아니라 **주제**로 짓고, 단어는 **밑줄(`_`)**로 잇습니다. 자바 패키지 이름에 하이픈(`-`)을 쓸 수 없기 때문입니다.
One experiment = one folder, named by **topic**, not by date, with words joined by **underscores** — Java package names can't contain hyphens.

```
cs/
  semaphore_throttle/
    README.md                 # TEMPLATE.md 양식으로 작성
    SemaphoreThrottle.java
```

- 순수 Java 실험은 빌드 도구 없이 단일 파일로 실행합니다: `java SemaphoreThrottle.java` (JDK 11+)
  Plain Java experiments run as single source files without a build tool.
- 의존성이 필요한 실험(Spring 등)만 해당 폴더 안에 별도 빌드 설정을 둡니다.
  Only experiments that need dependencies (e.g. Spring) carry their own build config.
- **예외:** 회사 실험은 JDK 8 + Eclipse로 실행하므로 단일 파일 실행(JDK 11+) 규칙의 예외로 둡니다. 이때 README의 Environment에 실행 방법을 적습니다.
  **Exception:** Experiments at work run on JDK 8 + Eclipse, so they are exempt from the single-file rule; record how they were run in the Environment section.

## 학습 기록 원칙 / How to Record

각 실험은 [`TEMPLATE.md`](TEMPLATE.md) 양식을 복사해 기록합니다. / Copy [`TEMPLATE.md`](TEMPLATE.md) for each experiment.

1. **Environment** — 어떤 환경에서 돌렸는가? / Where and on what did I run it?
2. **Question** — 무엇이 궁금한가? / What do I want to know?
3. **Hypothesis** — 어떻게 동작할 것이라 예상하는가? / What do I expect to happen?
4. **Experiment** — 어떻게 확인했는가? / How did I test it?
5. **Result** — 실제로 무엇이 관찰되었는가? / What did I actually observe?
6. **What I learned** — 예상과 무엇이 같고 달랐는가? / What matched or differed from my expectation?
7. **Hand over** — 실습·연구·다음 실험에 무엇을 넘기는가? / What goes to the build, the research and the next experiment?

다음에 확인할 질문 후보는 [`BACKLOG.md`](BACKLOG.md)에 모읍니다. / Candidate questions live in [`BACKLOG.md`](BACKLOG.md).

실험·실습·연구를 묶는 다섯 매듭은 [`BLUEPRINT.md`](BLUEPRINT.md) 3절, 공부 순서(자바·스프링·카프카 사다리)는 [`LADDER.md`](LADDER.md), 실험 순서는 [`QUEUE.md`](QUEUE.md)에 있습니다. / The five knots in [`BLUEPRINT.md`](BLUEPRINT.md), study ladder in [`LADDER.md`](LADDER.md), experiment order in [`QUEUE.md`](QUEUE.md).

## 원칙 / Rules

- 실험은 작고 독립적으로 유지합니다. Keep each experiment small and self-contained.
- 환경이 다르면 결과도 다를 수 있으므로 환경을 반드시 기록합니다. Always record the environment — results depend on it.
- GitSieve 같은 실제 사이드 프로젝트는 이 레포에 넣지 않고 별도 저장소로 관리합니다. Real side projects such as GitSieve live in their own repositories, not here.

## 실험 목록 / Experiment Log

| 날짜 / Date | 디렉터리 / Dir | 실험 / Experiment | 한 줄 결론 / One-line takeaway |
|---|---|---|---|
| 2026-10-08 | `cs/` | [race_condition](cs/race_condition/) | 락 없는 증가는 갱신을 잃고, JIT는 그 버그를 숨길 뿐이며, `volatile`은 원자성을 주지 않는다 — 락만 매번 정답 |
| 2026-10-12 | `cs/` | [lock_implementations](cs/lock_implementations/) | 정확성은 깃발을 CAS로 바꾸느냐로 갈리고, 속도는 기다리는 방식(돌기·재우기·순서 지키기)으로 갈린다 |
| 2026-11-05 | `cs/` | [semaphore_throttle](cs/semaphore_throttle/) | 세마포어 초기값은 동시 실행 수의 상한, 넘치는 요청은 기다리거나·버려지거나·잠깐 기다리다 버려지는 세 길뿐 — 처리량이 높은 쪽이 좋은 쪽이 아니다 |
| 2026-11-10 | `java/` | [bounded_queue_policy](java/bounded_queue_policy/) | 거부 정책은 과부하의 대가를 누구에게 지울지(넣는 쪽·새 일·오래된 일) 고르는 것이고, 대기열이 무한이면 정책은 불리지 않고 대가가 지연으로 숨는다 |
| 2026-12-18 | `java/` | [threadpool_params](java/threadpool_params/) | 풀은 대기열의 `offer`가 실패해야 최대 수로 늘어난다 — 대기열 종류가 풀의 성격을 정하고, 매개변수는 요구사항에서 거꾸로 계산한다 |
| 2026-12-19 | `java/` | [equals_hashcode_contract](java/equals_hashcode_contract/) | `equals`가 참이면 `hashCode`도 같아야 한다 — 둘은 같은 불변 필드로 함께 재정의한다 |
| 2026-12-24 | `java/` | [thread_cost](java/thread_cost/) | 스레드가 비싼 까닭은 만드는 시간(약 0.14ms)보다 개수에 있다 — 스택은 1MB씩 예약되지만 쓴 만큼만 차고, 풀은 그 개수를 묶는다 |
| 2026-12-30 | `java/` | [collection_choice](java/collection_choice/) | 비용은 찾아가는 비용과 옮기는 비용의 합이다 — `LinkedList`는 중간 삽입에서도 `ArrayList`보다 약 13배 느렸고, `PriorityQueue`는 전부 정렬하지 않아서 빠르다 |
