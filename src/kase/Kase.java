package kase;

import java.util.Objects;

/** Offline prototype for reviewing two Korean ASR hypotheses. */
public final class Kase {
    private Kase() {}

    public record Reading(String text, float meanScore, float numberScore) {
        public Reading {
            Objects.requireNonNull(text);
            if (!(meanScore >= 0 && meanScore <= 1 && numberScore >= 0 && numberScore <= 1))
                throw new IllegalArgumentException("Scores must be in [0,1]");
        }
        private float[] scores() { return new float[]{meanScore, numberScore}; }
    }

    public record Result(String text, String due, String reviewReason, boolean corrected) {
        public boolean needsReview() { return !reviewReason.isEmpty(); }
    }

    public static Result assess(Reading first, Reading retry) {
        String original = first.text().strip();
        String reason = Verify.risk(original, first.scores());
        String candidate = null;
        if (!reason.isEmpty() && retry != null && !retry.text().isBlank()) {
            reason = Verify.review(original, retry.text(), retry.scores());
            candidate = Consensus.rescue(original, retry.text(), first.scores(), retry.scores(), reason);
            if (candidate != null) reason = "";
        }
        String text = candidate == null ? original : candidate;
        if (text.isBlank()) reason = "인식문 없음";
        if (reason.isEmpty() && Consensus.unclear(text)) reason = "수량 또는 품목 설명 확인";
        return new Result(text, reason.isEmpty() ? Extract.due(text) : "-", reason, candidate != null);
    }
}
