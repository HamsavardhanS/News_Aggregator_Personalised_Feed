# Algorithm Update Plan

## 1. Sentiment Analysis (SentimentAnalysisService.java)
- **Inputs**: Title, Content.
- **Lexicons**: Load positive/negative words.
- **Formula**:
  - `score = (pos_title * 2) + (pos_content * 1) - (neg_title * 2) - (neg_content * 1)`
  - **Negation Handling**:
    - "not good" -> Treat "good" as negative logic (increment negative count).
    - "not bad" -> Treat "bad" as positive logic (increment positive count).
- **Classification**:
  - `> 2` -> POSITIVE
  - `< -2` -> NEGATIVE
  - Else -> NEUTRAL
- **Normalized Score**: `Math.min(1.0, Math.abs(score) / totalWords)`
- **Confidence**: `(posWords + negWords) / totalWords`

## 2. Bias Detection (BiasDetectionService.java)
- **Indicators**:
  - ALL CAPS words (+10 each, max ?) -> User says "ALL CAPS words +10". implies presence/count? Assuming count or presence. Let's assume per word but that bumps fast. "ALL CAPS words" implies the set of words. Let's say +10 per word.
  - `!!!` or `???` (+15)
  - Sensational words (+10)
  - Loaded adjectives (+10)
  - Source flag (+25)
- **Formula**: Sum weights. Cap at 100.
- **Categories**: 0-20 (Very Low), 21-40 (Low), 41-60 (Medium), 61-80 (High), 81-100 (Very High).
- **Confidence**: `detectedIndicatorsCount / 5` (Total types of indicators).

## 3. Trending Score (TrendingService.java)
- **Buckets**: 1h, 6h, 24h counts.
- **Momentum**: `(count_1h * 3) + (count_6h * 2) + (count_24h * 1)`
- **Score**: `momentum / maxMomentum` (Need to track maxMomentum globally or assume a theoretical max).
- **Labels**:
  - `1h > 6h` -> BREAKING
  - `6h stable` -> SUSTAINED
  - `1h rising` -> EMERGING
  - Declining -> DECLINING (How to define declining? `1h < 6h`?)

## 4. Personalization (RecommendationService/PersonalizationService)
- **Final Score**:
  - `CategoryMatch * 0.30`
  - `CredibilityScore * 0.20`
  - `RecencyScore * 0.20` (1 / (hours + 1))
  - `TrendingScore * 0.20`
  - `SentimentMatch * 0.10`

## 5. Duplicate Detection (DuplicateDetectionService.java)
- **Jaccard**: `|A ∩ B| / |A ∪ B| >= 0.6`
- **Shared Keywords**: `>= 3`

## 6. Credibility Score (Article Entity or new Service)
- `accuracy * 0.4 + biasNeutrality * 0.3 + nonSensational * 0.3`
- Need to ensure Article entity has `credibilityScore`.
