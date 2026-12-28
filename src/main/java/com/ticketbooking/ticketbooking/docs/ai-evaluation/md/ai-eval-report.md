# AI search evaluation

Date: 2026-12-27

**Correct: 19/20 (95.0%)**  
English: 9/10 | Japanese: 10/10  
Queries where the AI was unavailable and search fell back to plain text: 0

Robustness: nonsense input returns no filters: PASS | prompt-injection attempt produces no invalid category: FAIL

| # | Lang | Query | Result |
|---|---|---|---|
| 1 | EN | tech events in Tokyo | PASS |
| 2 | EN | live music in Osaka next month | PASS |
| 3 | EN | business networking events | PASS |
| 4 | EN | running or sports events in Tokyo | PASS |
| 5 | EN | art exhibitions this weekend | PASS |
| 6 | EN | something fun tomorrow in Tokyo | FAIL |
| 7 | EN | startup pitch events | PASS |
| 8 | EN | AI meetups for engineers | PASS |
| 9 | EN | jazz concerts in Shinjuku | PASS |
| 10 | EN | pottery workshop in Osaka | PASS |
| 11 | JA | 東京の技術イベント | PASS |
| 12 | JA | 大阪の音楽ライブ | PASS |
| 13 | JA | 来月のビジネス交流会 | PASS |
| 14 | JA | 今週末の東京のスポーツイベント | PASS |
| 15 | JA | 明日開催のイベント | PASS |
| 16 | JA | 大阪のアート展 | PASS |
| 17 | JA | 東京のジャズライブ | PASS |
| 18 | JA | 渋谷のエンジニア向けミートアップ | PASS |
| 19 | JA | 大阪のスタートアップピッチ | PASS |
| 20 | JA | マラソンやランニングのイベント | PASS |

## Failures
- #6 "something fun tomorrow in Tokyo"
  - expected: category=null, location=[Tokyo], dates=TOMORROW
  - got: category=OTHER, location=Tokyo, from=2026-12-28, to=2026-12-28, q=null
