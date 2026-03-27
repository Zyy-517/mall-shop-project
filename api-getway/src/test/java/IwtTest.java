import cn.hutool.jwt.JWT;
import cn.hutool.jwt.JWTUtil;
import cn.hutool.jwt.signers.JWTSigner;
import cn.hutool.jwt.signers.JWTSignerUtil;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

public class IwtTest {

    @Test
    public void testCreateJwt(){
        Map<String,Object> userInfo = new HashMap<>();
        userInfo.put("id",10);//用户ID
        userInfo.put("username","zhangsan");//用户名
        userInfo.put("roles","productAdmin,orderAdmin");//用户角色
        userInfo.put("expire",1*60*60*1000);//1小时后过期
        String token = JWTUtil.createToken(userInfo,"110".getBytes());
        System.out.println("令牌如下：");
        System.out.println(token);
    }

    @Test
    public void testVerifyJwt(){
        String token = "eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJyb2xlcyI6InByb2R1Y3RBZG1pbixvcmRlckFkbWluIiwiZXhwaXJlIjozNjAwMDAwLCJpZCI6MTAsInVzZXJuYW1lIjoiemhhbmdzYW4ifQ.nsHpiKsgatYZ6MVsBmZdeaC6kUrvzVlRw1oSMWilmKk";
        if (JWTUtil.verify(token,"110".getBytes())){
            System.out.println("令牌有效");
        }else {
            System.out.println("令牌无效");
        }
    }

    @Test
    public void testJWTParse(){
        String token = "eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJyb2xlcyI6InByb2R1Y3RBZG1pbixvcmRlckFkbWluIiwiZXhwaXJlIjozNjAwMDAwLCJpZCI6MTAsInVzZXJuYW1lIjoiemhhbmdzYW4ifQ.nsHpiKsgatYZ6MVsBmZdeaC6kUrvzVlRw1oSMWilmKk";
        //对给定的令牌进行解析
        JWT jwt = JWTUtil.parseToken(token);
        System.out.println(jwt.getPayload());
        System.out.println(jwt.getPayload().getClaim("id"));
        System.out.println(jwt.getPayload().getClaim("roles"));
        System.out.println("加密算法: "+jwt.getAlgorithm());
        //验证令牌是使用签名
        JWTSigner signer = JWTSignerUtil.createSigner("HS256","110".getBytes());
        System.out.println(jwt.verify(signer));
    }
}
