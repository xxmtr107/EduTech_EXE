package com.edutech.exam.domain.policy;

import com.edutech.exam.domain.model.enums.ViolationSeverity;
import com.edutech.exam.domain.model.vo.TabSwitchCount;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AntiCheatPolicyTest {

    @Test
    void evaluateTabSwitch_thresholds() {
        assertThat(AntiCheatPolicy.evaluateTabSwitch(new TabSwitchCount(2)))
                .isEqualTo(ViolationSeverity.LOW);
        assertThat(AntiCheatPolicy.evaluateTabSwitch(new TabSwitchCount(3)))
                .isEqualTo(ViolationSeverity.MEDIUM);
        assertThat(AntiCheatPolicy.evaluateTabSwitch(new TabSwitchCount(5)))
                .isEqualTo(ViolationSeverity.HIGH);
        assertThat(AntiCheatPolicy.evaluateTabSwitch(new TabSwitchCount(10)))
                .isEqualTo(ViolationSeverity.LOCK);
    }
}
