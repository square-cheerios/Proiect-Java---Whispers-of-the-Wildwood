package com.wildwood.narrative;

/**
 * Urmareste cei trei indicatori narativi din Sectiunea 6
 * si determina unul dintre cele 3 finaluri posibile.
 */
public class StoryState {
    public enum EndingType {
        NONE(
                "",
                ""
        ),
        GOOD_GUARDIAN(
                "FINAL BUN: GARDIANA PADURII",
                "Cu sprijinul satenilor si al spiritelor padurii, ai oprit defrisarea. Padurea ramane vie, iar magia ta este respectata."
        ),
        BAD_CROWN_PACT(
                "FINAL RAU: PACTUL CU COROANA",
                "Te-ai aliat cu Regele Aldric pentru putere si protectie. Regatul s-a extins, dar padurea fermecata a fost sacrificata."
        ),
        TRAGIC_JUDGMENT(
                "FINAL TRAGIC: JUDECATA",
                "Suspiciunea satenilor si conflictul cu coroana au escaladat. Vrajitoarea a fost capturata, iar soarta padurii ramane in umbra."
        );

        public final String title;
        public final String summary;

        EndingType(String title, String summary) {
            this.title = title;
            this.summary = summary;
        }
    }

    private int forestProtection = 50;
    private int villagerTrust = 30;
    private int kingAlliance = 20;
    private EndingType ending = EndingType.NONE;

    public void applyDeltas(int forestDelta, int villagerDelta, int kingDelta) {
        forestProtection = clamp(forestProtection + forestDelta);
        villagerTrust = clamp(villagerTrust + villagerDelta);
        kingAlliance = clamp(kingAlliance + kingDelta);
    }

    public void evaluateEnding() {
        if (kingAlliance >= 55) {
            ending = EndingType.BAD_CROWN_PACT;
        } else if (forestProtection >= 65 && villagerTrust >= 45) {
            ending = EndingType.GOOD_GUARDIAN;
        } else {
            ending = EndingType.TRAGIC_JUDGMENT;
        }
    }

    public void setValues(int forest, int villager, int king) {
        this.forestProtection = clamp(forest);
        this.villagerTrust = clamp(villager);
        this.kingAlliance = clamp(king);
        this.ending = EndingType.NONE;
    }

    private int clamp(int value) {
        return Math.max(0, Math.min(100, value));
    }

    public int getForestProtection() {
        return forestProtection;
    }

    public int getVillagerTrust() {
        return villagerTrust;
    }

    public int getKingAlliance() {
        return kingAlliance;
    }

    public EndingType getEnding() {
        return ending;
    }
}
