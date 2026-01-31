package com.example.xiangmu.rabbitmq;

import com.example.xiangmu.Entity.User;
import com.example.xiangmu.service.ISeckillService;
import com.example.xiangmu.vo.GoodsVo;
import com.example.xiangmu.service.IGoodsService;
import com.example.xiangmu.vo.RespBean;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class MQReceiver {

    @Autowired
    private ISeckillService seckillService;

    @Autowired
    private RedisTemplate redisTemplate;

    @Autowired
    private IGoodsService goodsService;

    /**
     * 监听 seckillQueue 队列
     * 只要队列里有消息，这个方法就会自动触发
     */
    @RabbitListener(queues = "seckillQueue")
    public void receive(String msg) {
        log.info("接收到消息：" + msg);

        // 1. 解析消息 (格式：userId:goodsId)
        String[] split = msg.split(":");
        if (split.length != 2) {
            log.error("消息格式错误");
            return;
        }
        long userId = Long.parseLong(split[0]);
        long goodsId = Long.parseLong(split[1]);

        // 2. 构造一个 User 对象 (因为 Service 需要 User 对象)
        User user = new User();
        user.setId(userId);

        // 3.再次判断库存 (虽然 Controller 预减过，但为了数据安全，数据库层面还是要查一下)
        // 这一步其实复用 seckillService.doSeckill 里的逻辑即可，它里面有数据库查库存
        GoodsVo goodsVo = goodsService.findGoodsVoByGoodsId(goodsId);
        if (goodsVo.getStockCount() < 1) {
            log.warn("库存不足，无法下单");
            return;
        }

        // 4. 判断是否重复抢购 (数据库层面双重保险)
        // 其实 redisTemplate 在 Controller 判断过了，这里可以省略，或者为了稳健再查一次 Redis 或 DB
        // 这里我们直接调用 Service，Service 里有查 t_seckill_order 表的逻辑，所以是安全的

        // 5. 执行真正的秒杀事务 (写数据库)
        seckillService.doSeckill(user, goodsId);

        log.info("用户 {} 秒杀商品 {} 成功，订单已创建！", userId, goodsId);
    }
}