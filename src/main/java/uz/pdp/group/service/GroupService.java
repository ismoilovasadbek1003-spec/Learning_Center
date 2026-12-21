package uz.pdp.group.service;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import uz.pdp.group.dto.GroupDto;
import uz.pdp.group.entity.Group;
import uz.pdp.group.exceptions.GroupNotFoundException;
import uz.pdp.group.exceptions.GroupsFullException;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Service
public class GroupService {

    private final JdbcTemplate jdbcTemplate;

    public GroupService(@Qualifier("groupJdbcTemplate") JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }


    public void save(GroupDto groupDto, MultipartFile file) throws IOException {
        String image = null;
        if (file != null && !file.isEmpty()) {
            String original = file.getOriginalFilename();
            image = UUID.randomUUID() + original.substring(original.lastIndexOf("."));

            String folder = "C:/Users/user/Desktop/G64/Module8/Learning_Center/src/main/java/uz/pdp/group/files";
            new File(folder).mkdirs();
            file.transferTo(new File(folder, image));
        }

        var sql = "insert into groups(name, courseName, capacity, studentCount, image) values (?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql,
                groupDto.getName(),
                groupDto.getCourseName(),
                groupDto.getCapacity(),
                groupDto.getStudentCount(),
                image);
    }

    public Group findById(Integer id) {
        var sql = "select * from groups where id=?";
        BeanPropertyRowMapper<Group> mapper = BeanPropertyRowMapper.newInstance(Group.class);
        List<Group> list = jdbcTemplate.query(sql, mapper, id);
        if (list.isEmpty()) {
            throw new GroupNotFoundException("Group not found by given id : " + id);
        }
        return list.get(0);
    }

    public List<Group> findAll() {
        var sql = "select * from groups";
        BeanPropertyRowMapper<Group> mapper = BeanPropertyRowMapper.newInstance(Group.class);
        return jdbcTemplate.query(sql, mapper);
    }

    public void delete(Integer id) {
        findById(id);
        var sql = "delete from groups where id = ?";
        jdbcTemplate.update(sql, id);
        System.out.println("Guruh o'chirildi");
    }

    public Resource findImage(String name) {
        String folder = "C:/Users/user/Desktop/G64/Module8/Learning_Center/src/main/java/uz/pdp/group/files";
        File image = new File(folder, new File(name).getName());
        return image.isFile() ? new FileSystemResource(image) : null;
    }

    public void join(Integer id) {
        Group group = findById(id);
        var sql =
                "update groups set studentCount = studentCount + 1 where id = ? and studentCount < capacity";
        int updated = jdbcTemplate.update(sql, id);
        if (updated == 0) {
            throw new GroupsFullException("Group " + group.getName() + " is full");
        }
    }


}
