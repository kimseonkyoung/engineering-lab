# Queue — 실험 대기열

순서와 내용은 기술 과외에서 정하고, 날짜는 일정 담당이 주간 상황판에 붙인다. 이 문서에는 날짜를 적지 않는다. 끝난 실험은 `■`로 바꾸고 [`CONCEPTS.md`](CONCEPTS.md) 카드를 채운다.

2026-12-14 개편: 이직 실험과 AI 엔지니어링 실험(가닥 F)을 하나의 대기열로 합쳤다. 회사 실험 칸은 **이직 2 : AI 1**로 섞는다. 이직 지원 기간(2027년 2~5월)에 면접 변별점 실험이 끊기지 않게 하기 위해서다.

## 회사 실험 칸 (JDK 8 + Eclipse, 한 번에 30~40분)

| 순번 | 상태 | 실험 | 줄 | 마디 | 핵심 질문 |
|---|---|---|---|---|---|
| — | ■ | `cs/semaphore_throttle` | 이직 | A2·A4 | 세마포어 초기값과 넘치는 요청의 세 길 |
| — | ■ | `java/bounded_queue_policy` | 이직 | A4·E3 | 거부 정책은 과부하의 대가를 누구에게 지우나 |
| 1 | □ | `java/threadpool_params` 닫기 | 이직 | E3 | 코어·큐·최대는 어떤 순서로 작동하나 (3·4단계: 시작 순서, 코어 시간 만료, 무한 큐) |
| 2 | □ | `java/thread_cost` | 이직 | A1 | 스레드 1개의 시간·메모리·스택 비용, 1만 개면 어디서 터지나 |
| 3 | □ | `java/condition_bounded_buffer` | 이직 | E4 | 조건 변수로 유한 버퍼를 만들 때 왜 `while`로 다시 확인하나 |
| 4 | □ | `ai/temperature_sampling` (M0) | AI | F5 | 온도가 다음 토큰 분포를 어떻게 바꾸나 |
| 5 | □ | `security/session_vs_token` × 2회 | 이직 | B3 | 세션과 서명 토큰은 위변조·만료·폐기를 어디서 잡나 |
| 6 | □ | `security/token_refresh_race` ★ | 이직 | B3·A2 | 같은 리프레시 토큰으로 동시 갱신하면 둘 다 성공하나 |
| 7 | □ | `ai/eval_sample_size` (S1) | AI | F1 | 몇 문항이면 두 답변기의 차이를 믿나 |
| 8 | □ | `security/policy_engine_mini` | 이직 | B3·C6 | 역할 기반과 속성 기반 검사를 바꿔 끼우면 무엇이 달라지나 |
| 9 | □ | `java/classloader_identity` | 이직 | D1 | 같은 `.class`를 로더 둘로 올리면 왜 캐스팅이 깨지나 |
| 10 | □ | `ai/retrieval_recall` 1부 (S2) | AI | F2 | 청크 크기와 키워드 검색(TF-IDF·BM25) 재현율 |
| 11 | □ | `java/lambda_indy` | 이직 | D2 | 람다는 왜 `invokedynamic`인가 |
| 12 | □ | `java/reflection_cost` | 이직 | D3 | `Method.invoke`는 1회와 1만 회에서 왜 비용이 다른가 |
| 13 | □ | `ai/batching_latency` (S3) | AI | F3 | 묶음 크기·대기 한도와 처리량·p99 |
| 14 | □ | `java/jit_compilation_log` | 이직 | D4 | 뜨거운 코드 판정과 OSR |
| 15 | □ | `java/double_checked_locking` | 이직 | D6 | `volatile` 없는 이중 검사 잠금은 왜 깨지나 |
| 16 | □ | `ai/tiny_model_training` (M1) | AI | F4 | 학습 반복·손실·과적합을 코드로 보기 |
| 17 | □ | `java/hashmap_internals` × 2회 | 이직 | E1 | 리사이즈·트리화·노드 크기 |
| 18 | □ | `java/fail_fast_iterator` | 이직 | E2 | `ConcurrentModificationException`은 무엇을 세나 |
| 19 | □ | `ai/model_memory_estimate` (M2) | AI | F6 | 모델 정보로 계산한 메모리가 실제와 맞나 |
| 20 | □ | `java/type_erasure` | 이직 | E5 | 제네릭 타입은 런타임에 어떻게 사라지나 |
| 21 | □ | `java/gc_generations` | 이직 | D5 | 짧게·오래 사는 객체가 GC 로그에서 어떻게 다르나 |
| 22 | □ | `ai/quantization_int8` (M3) | AI | F4 | 8비트로 줄이면 크기와 정확도가 얼마나 바뀌나 |
| 23 | □ | `java/stream_laziness` | 이직 | E6 | 중간 연산은 언제 실행되나 |
| 24 | □ | `java/bytebuffer_states` | 이직 | E7 | `flip`·`compact`·`clear`에서 위치·한계가 어떻게 움직이나 |
| 25 | □ | `java/instrument_agent` × 2회 | 이직 | D7 | 로딩 시점에 클래스를 바꾸면 무엇이 가능한가 |
| 26 | □ | `spring/self_invocation` | 이직 | C6 | 자기 호출에는 왜 프록시가 안 걸리나 (토비 6장 뒤) |

## 집 칸 (회사 순서와 따로 감)

| 순서 | 실험 | 마디 | 비고 |
|---|---|---|---|
| 1 | `spring/toby_01_notifier_steps` 6단계 → 1.6 싱글톤 | C1 | 진행 중 |
| 2 | 옛 사본에서 살린 실험 3개 검수 | C1·A2 | 상속·다형성 함정, `ReentrantLock` 대기 상태, 상속 대 인터페이스 |
| 3 | 파이썬 대조: S1 → S2 2부(임베딩·혼합 검색) → M1 → M2 → M3 | F1~F6 | 자바 결과를 라이브러리 결과와 맞춰 봄. 복제가 아니라 검산 |
| 4 | 하네스 클라우드 줄: H0 → H1 → H3 → H4 → H2 | B2·B4 | 미니 PC 클로드 코드. 하네스 책 완독·깃시브 0.1판 뒤 |
| 5 | M4 `ai/char_transformer` → M5 `ai/local_llm_inference` → M6 `ai/qlora_finetune` | F4~F6 | 여름방학. M5는 미니 PC CPU와 데스크톱 그래픽카드 비교 |
| 6 | 하네스 로컬 줄: H1~H7을 로컬 모델(젬마·큐웬)로 | B2·B4 | M5 뒤 |
| 7 | 내부 해석: I1 `ai/interp_logit_lens` → I2 `ai/interp_activation_patching` → I3 `ai/interp_scale_compare` | B5 | M4·M5 뒤, 데스크톱 그래픽카드(8GB). 2027년 안에 이어서 진행 |
| 흥미 | `ai/ngram_entropy`, `java/thread_lifecycle` | F5·A1 | 여유가 있을 때 |

## 하네스 실험 운영 규칙

- 하네스 자체는 다른 대화에서 만들어 별도 저장소에 올린다. 여기서는 잰다.
- 실험 README에 하네스 저장소 커밋 번호와 모델 이름·크기·양자화 수준을 적는다.
- 모든 실험에 통과율과 함께 토큰 수와 걸린 시간을 기록한다.
- API 키·개인 경로가 세션 기록에 섞이지 않게 커밋 전에 걸러 낸다(H0에서 거르는 단계를 같이 만든다).
- 미니 PC 에이전트로 돌리는 실험에는 형식 끝에 **호출 점검**(불린 스킬을 시험표와 대조)을 붙인다.

## 제약

- 회사 실험은 JDK 8 + Eclipse. "× 2회"는 이틀로 나눈다. 회사 PC에는 파이썬이 없으므로 AI 실험도 회사에서는 자바로 한다.
- 묶음 안 순서 유지: 1→2→3, 5→6→8, 9→11→12→20, 17→18. 6번(`token_refresh_race`)은 3번(조건 변수) 뒤면 된다(동기화 A2만 필요. 옛 대기열의 "동시성 1~10번 뒤" 조건을 완화).
- AI 실험은 『AI 엔지니어링』을 해당 장까지 읽은 뒤에 한다 (M0 2장, S1 3·4장, S2 6장, S3 9장).
- 26번은 토비 6장 진도에 묶인다.
- 밀릴 때는 순번만 뒤로 민다. 건너뛰지 않는다.
- 옛 11번(`toby_01_dao_separation`)은 알림 발송 1~6단계 실습으로 흡수했다.
- 형식은 스킬 트리 훈련 강도: 예측(P) → 판정 기준(R, 한 줄은 본인이 빈칸으로) → 실행 → 대조 → 일지 한 줄.

## 이직 후

[`CONCEPTS.md`](CONCEPTS.md)의 ★ 없는 항목. 도달 시 여기에 순번을 붙인다.
