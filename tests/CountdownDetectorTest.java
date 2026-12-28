import local.hongguo.adhelper.CountdownDetector;

public final class CountdownDetectorTest {
    public static void main(String[] args) {
        CountdownDetector d = new CountdownDetector();
        assert !d.observe(false, 3, false, 0);
        assert !d.observe(false, 0, true, 4000);
        assert !d.observe(true, 0, true, 5000);
        d.reset();
        assert !d.observe(true, 3, false, 0);
        assert !d.observe(true, 2, false, 1000);
        assert !d.observe(true, 1, false, 2000);
        assert !d.observe(true, 0, true, 3000);
        assert d.observe(true, 0, true, 3600);
        assert !d.observe(true, 0, true, 5000);
        assert !d.observe(true, 3, false, 6000);
        assert !d.observe(false, null, false, 8000);
        assert !d.observe(true, 2, false, 9000);
        assert !d.observe(true, 1, false, 10000);
        assert !d.observe(true, null, true, 11000);
        assert d.observe(true, null, true, 11600);
        d.reset();
        assert !d.observe(true, 5, false, 0);
        assert !d.observe(true, 5, false, 30000);
        assert !d.observe(true, null, true, 31000);
        d.reset();
        assert !d.observe(true, 2, false, 0);
        assert !d.observe(true, 1, false, 1000);
        assert !d.observe(true, 30, false, 2000);
        assert !d.observe(true, null, true, 3000);
        assert !d.observe(true, null, false, 60000);
        d.reset();
        assert !d.observe(true, null, true, 0);
        assert d.observe(true, null, true, 600);
        assert !d.observe(true, null, true, 4000);
        // 跳过等待可配置：调小后按新值触发，越界值被钳制
        d.reset();
        d.readyDelayMs(200);
        assert !d.observe(true, null, true, 0);
        assert !d.observe(true, null, true, 199);
        assert d.observe(true, null, true, 200);
        d.reset();
        d.readyDelayMs(-50);
        assert d.observe(true, null, true, 0);
        d.readyDelayMs(600);
        d.reset();
        assert !d.observe(true, null, true, 0);
        assert !d.observe(true, 5, false, 400);
        assert !d.observe(true, null, false, 4000);
        d.reset();
        assert !d.observe(true, null, true, 0);
        assert !d.observe(false, null, false, 300);
        assert !d.observe(true, null, true, 500);
        assert d.observe(true, null, true, 1100);
        // 盲划回退：只有广告标记可见（横屏播放常见），读不到倒计时与结束提示
        d.reset();
        assert !d.observeBlind(true, null, false, 0);
        assert !d.observeBlind(true, null, false, 1200);
        assert d.observeBlind(true, null, false, 1600);
        assert !d.observeBlind(true, null, false, 4000);
        assert d.observeBlind(true, null, false, 6000);
        assert !d.observeBlind(true, null, false, 7600);
        assert d.observeBlind(true, null, false, 10000);
        // 倒计时或结束提示可读时，盲划不介入
        d.reset();
        assert !d.observeBlind(true, 5, false, 0);
        assert !d.observeBlind(true, 4, false, 1600);
        assert !d.observeBlind(true, null, false, 3000);
        d.reset();
        assert !d.observeBlind(true, null, true, 0);
        assert !d.observeBlind(true, null, true, 6000);
        // 标记消失一帧后重新出现，仍按上次盲划时间间隔重试
        d.reset();
        assert !d.observeBlind(true, null, false, 0);
        assert d.observeBlind(true, null, false, 1600);
        assert !d.observeBlind(false, null, false, 2000);
        assert !d.observeBlind(true, null, false, 2400);
        assert !d.observeBlind(true, null, false, 4000);
        assert d.observeBlind(true, null, false, 5600);
        // 完整重置后重新等待稳定期
        d.reset();
        assert !d.observeBlind(true, null, false, 0);
        assert d.observeBlind(true, null, false, 1500);
        System.out.println("Countdown state regression checks passed.");
    }
}
