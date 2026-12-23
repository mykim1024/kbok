package com.example.kbok.domain.player.compare;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;

public class VerdictJudgeTest {
    
    @Test
    void 상위_퍼센트가_같으면_비슷하다(){
        assertThat(VerdictJudge.judge(20,20)).isEqualTo(Verdict.EVEN);
    }

    @Test
    void 차이가_9퍼센트포이면_아직_비슷하다(){
        assertThat(VerdictJudge.judge(20, 29)).isEqualTo(Verdict.EVEN);
    }

    @Test
    void 차이가_10퍼센트포인트부터_앞선다(){
        assertThat(VerdictJudge.judge(20,30)).isEqualTo(Verdict.FIRST);
    }

    @Test
    void 차이가_29퍼센트포인트면_아직_그냥_앞선다() {
        assertThat(VerdictJudge.judge(10, 39)).isEqualTo(Verdict.FIRST);
    }

    @Test
    void 차이가_30퍼센트포인트부터_확실히_앞선다() {
        assertThat(VerdictJudge.judge(3, 33)).isEqualTo(Verdict.FIRST_CLEAR);
    }

    @Test
    void 두번째_선수가_좋으면_반대로_판정한다() {
        assertThat(VerdictJudge.judge(41, 3)).isEqualTo(Verdict.SECOND_CLEAR);
        assertThat(VerdictJudge.judge(38, 12)).isEqualTo(Verdict.SECOND);
    }
}
