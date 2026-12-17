## Threshold tuning (Day 4)
I measured the top cosine similarity for 5 in-scope and 4 out-of-scope questions.
In-scope scores ranged from 0.731 to 0.803; out-of-scope from 0.464 to 0.638.
I set the minimum similarity to 0.68, in the gap between the two groups.
Limitation: a banking question with no matching FAQ (home loan rate) scored 0.638,
so the threshold alone cannot catch it. The LLM prompt adds a second check.
I will re-tune with a larger evaluation set.