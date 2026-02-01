There are 10 songs in a playlist. Need to implement shuffle functionality which would return a random song and also need to make sure that song is not played again. Follow-up: How will you scale it when there are 1 million songs. Previous constraints and Get Random song should return in constant time.


Assumptions (explicit)

1. A “shuffle session” plays each song at most once until exhaustion; then you can reset/reshuffle.
2. getRandom() must be uniform over the remaining songs and O(1) time.
3. Memory can be O(n) for the playlist (n = number of songs).
4. For now: one playlist at a time per session; multiple users => multiple independent sessions.
5. Songs are immutable during playback; later we’ll handle add/remove/move during session.



playlist <>--- aggregation --- songs

shuffleSession 
- list song ids
- boundary
- 