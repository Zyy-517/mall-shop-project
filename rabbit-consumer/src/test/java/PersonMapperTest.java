import com.mdxq.mall.RabbitConsumerApp;
import com.mdxq.mall.entity.Person;
import com.mdxq.mall.mapper.PersonMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = RabbitConsumerApp.class)
public class PersonMapperTest {
    @Autowired
    private PersonMapper personMapper;

    @Test
    public void t1(){
        Person person = personMapper.selectOneById(1);
        personMapper.updateBalance(500,person.getId(),person.getVersion());
        personMapper.updateBalance(500,person.getId(),person.getVersion());
        personMapper.updateBalance(500,person.getId(),person.getVersion());
        personMapper.updateBalance(500,person.getId(),person.getVersion());
    }
}
