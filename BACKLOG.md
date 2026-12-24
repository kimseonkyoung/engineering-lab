# Backlog

공부한 내용이 없는 날 여기서 하나 꺼내 실험합니다. 실험을 마치면 줄을 지우고 README 실험 목록에 올립니다.
Pick one when there's nothing new to test. Remove the line once done and add it to the Experiment Log.

## cs/

- [ ] 테스트 앤 테스트 앤 셋(`while (state.get() == 1 || !state.compareAndSet(0, 1)) {}`)으로 바꾸면 `spin`이 `reentrant`만큼 빨라지는가? → 캐시 줄 핑퐁 가설 검증 *(lock_implementations 후속, 락 심화 L-1)*
- [ ] `spin`의 대기 루프에 `Thread.yield()`를 넣으면 속도와 흔들림이 어떻게 변하는가? *(lock_implementations 후속, OSTEP 28.13)*
- [ ] B(`-Xint`)를 현재 코드로 다시 돌려 `JVM args=[-Xint]`가 찍힌 결과로 교체한다 *(race_condition 후속)*
- [ ] 생산자·소비자(유한 버퍼)를 세마포어로 구현하고 버퍼 크기별 처리량 비교
- [ ] 연결 대기열(backlog)이 꽉 찼을 때 클라이언트는 무엇을 보는가 (Java 소켓)
- [ ] 네이글 알고리즘 on/off(`TCP_NODELAY`)에 따른 작은 쓰기의 지연 차이
- [ ] 연결을 빠르게 열고 닫을 때 TIME_WAIT가 쌓이는 현상 관찰
- [ ] `HashMap` 크기 재조정 시점과 비용 — 초기 용량 지정 전후 비교

## java/

- [ ] `java/thread_lifecycle` — `start()`하면 OS 스레드가 정말 생기나, 스레드 덤프와 OS 프로세스 뷰에서 같은 스레드를 찾을 수 있나 *(A1, 2026-12-16 대기열에서 내림: 첫 파이썬 실험 두 개를 넣는 대신)*

- [ ] 스택이 실제로 차는 모습: 재귀 깊이를 늘리면 스레드 하나의 실제 메모리가 50KB에서 어디까지 오르나, 돌아온 뒤에 다시 줄어드나 *(A1, thread_cost 후속. 고민: 스프링 요청 하나의 호출 깊이는 그중 어디쯤인가)*
- [ ] 인터럽트: `sleep`·`acquire`·`tryAcquire(timeout)`·`wait`·`join`에서 잠든 스레드와 보통 반복문을 도는 스레드에 각각 `interrupt()`를 보내면 무엇이 다른가 — 깨어나는 시간, 예외 발생 여부, 깃발(`isInterrupted`) 상태, `catch`에서 깃발을 다시 세우지 않으면 스레드 풀 `shutdownNow()`가 멈추지 못하는가 *(A1, semaphore_throttle 후속, 김영한 고급 1편 3절)* → `java/thread_interrupt`
- [ ] `fair` 실행 중 `jcmd <PID> Thread.print`로 대기 스레드가 `WAITING (parking)` 상태인지 확인 → `java/reentrantlock_state` *(lock_implementations 후속, 락 심화 L-3)*
- [ ] 같은 스레드가 `SpinLock`을 두 번 잡으면 어떻게 되는가? `ReentrantLock`은? (재진입) *(lock_implementations 후속)*
- [ ] `Semaphore`의 fair 옵션이 처리량과 대기 순서에 주는 영향
- [ ] `-XX:+PrintCompilation`으로 `noLock`이 C2(단계 4)로 컴파일되는 시점과, A에서 손실이 사라지는 회차가 일치하는가? (`%` 표시 = OSR) *(race_condition 후속)*
- [ ] `AtomicInteger.incrementAndGet()`과 `LongAdder`를 같은 표에 추가하면 정확성과 시간은? *(race_condition 후속, OSTEP 28.9 비교 후 교환 이후)*
- [ ] `volatile` 없는 종료 플래그(`while (!stop)`)가 실제로 멈추지 않는가? *(race_condition 후속 — 같은 원리: JIT가 읽기를 반복문 밖으로 끌어냄)*
- [ ] 상속·다형성: 오버라이딩된 메서드를 생성자에서 호출하면 무슨 일이 생기는가
- [ ] 예외: 체크 예외 vs 언체크 예외 — 트랜잭션 롤백 규칙과 연결 *(토비 4장 대비)*
- [ ] 장애 격리: 외부 호출이 연달아 실패하면 한동안 부르지 않는 차단기를 두면 회복이 빨라지나, 언제 다시 불러 봐야 하나 *(A4, 2026-12-23 후보. 14번 뒤. 고민: 동시성 한도와 시간 초과가 있는데도 차단기가 더 막아 주는 것이 있나)*
- [ ] *(11월~)* 이펙티브 자바 항목 중 실험으로 검증 가능한 것

## spring/

- [ ] 토비 1장: 상속으로 분리한 DAO vs 인터페이스로 분리한 DAO — 조합이 늘 때 클래스 수
- [ ] 토비 1장: `DaoFactory` 직접 호출 vs 애플리케이션 컨텍스트 `getBean` — 같은 객체인가
- [ ] 토비 3장: 템플릿·콜백으로 자원 해제 중복 제거
- [ ] 토비 6장: `java.lang.reflect.Proxy`로 다이내믹 프록시 직접 만들기
- [ ] 토비 6장: 자기 호출(self-invocation) 시 트랜잭션이 적용되지 않는 현상 재현

## netty/

- [ ] 이벤트 루프 스레드에서 블로킹 작업을 하면 다른 채널은 어떻게 되는가

## database/

- [ ] 격리 수준별 이상 현상(더티 리드, 반복 불가능 읽기, 팬텀) 재현 *(SQLP)*
- [ ] 복합 인덱스 컬럼 순서에 따른 실행 계획 차이 *(SQLP)*
- [ ] 중첩 루프 조인 vs 해시 조인 — 데이터 크기별 실행 계획 *(SQLP)*

## ai/

> AI 실험은 2026-12-14에 가닥 F(AI 엔지니어링)로 정리해 [`QUEUE.md`](QUEUE.md)와 [`CONCEPTS.md`](CONCEPTS.md)의 F1~F6로 옮겼다. 실험 원칙: 로컬 JDK로 직접 구현 → 작은 예제 손계산으로 검산 → 집에서 파이썬 라이브러리 결과와 대조.

- [ ] `ai/ngram_entropy` — 문맥이 길수록 다음 글자 엔트로피가 줄어드나, 한글 대 영어 (섀넌 1951) *(F5, 2026-12-16 대기열에서 내림: M4 ①단계 신경망 언어 모델이 같은 물음을 다룸)*
- [ ] `ai/interp_scale_compare` — 피티아를 크기별로 비교하면 같은 행동을 만드는 층이 어떻게 달라지나 *(B5, 2026-12-23 대기열에서 내림: 후보 23의 첫 실험을 넣는 대신)*
- [ ] 비밀번호 저장: 빠른 해시와 느린 해시(PBKDF2)의 한 번 계산 비용 차이와 그것이 왜 방어가 되나, 비교는 왜 상수 시간이어야 하나 *(B3, 면접 질문 목록 밖이라 보류)* → `security/password_hashing`
- [ ] `ai/graph_vs_vector_retrieval` — 문서에서 뽑은 개체·관계 그래프를 얹으면 벡터만 쓸 때보다 어떤 질문에서 정답률이 오르나, 어떤 질문에서는 차이가 없나 *(F2, 2026-12-23 후보. S2 2부 뒤. 고민: 그래프를 만드는 비용만큼 여러 문서를 건너가는 질문이 실제로 많은가)*

## 만들기 (실습)

> 정해진 순서는 부하 측정기 → 미니 톰캣·미니 MVC → 미니 하네스 → 미니 카프카([`BLUEPRINT.md`](BLUEPRINT.md) 3절). 아래는 그 밖의 후보다. 고민: 미니 톰캣을 끝까지 만들고 나서도 만들고 싶은가.

- [ ] 로드밸런서 — 상태 점검으로 죽은 서버를 걸러 내기 *(한도, 미니 톰캣 두 대 앞에)*
- [ ] 미니 레디스 — 만료가 있는 키-값 저장소를 스레드 하나로 *(한도, 네티 이벤트 루프와 비교)*
- [ ] 미니 깃 — `.git` 폴더의 객체를 읽는 것부터 *(기록)*
- [ ] 파일 시스템 — 껐다 켜도 남는 가상 디스크 *(기록, OSTEP)*
- [ ] 벡터DB — 저장·유사도·색인 *(속, S2 2부와 겹침)*
