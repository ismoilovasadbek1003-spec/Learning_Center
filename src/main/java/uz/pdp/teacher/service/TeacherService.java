package uz.pdp.teacher.service;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import uz.pdp.teacher.entity.Teacher;
import uz.pdp.teacher.exception.TeacherNotFoundException;

import java.util.List;

@Service
public class TeacherService {
    private final JdbcTemplate jdbcTemplate;

    public TeacherService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Teacher findById(Integer id) {
        var sql = "select * from teachers where id = ?";
        BeanPropertyRowMapper<Teacher> mapper = BeanPropertyRowMapper.newInstance(Teacher.class);
        try {
            return jdbcTemplate.queryForObject(sql, mapper, id);
        } catch (EmptyResultDataAccessException e) {
            throw new TeacherNotFoundException("Berilgan id(" + id + ") bo'yicha o'qituvchi topilmadi");
        }
    }


    public List<Teacher> findAll() {
        var sql = "select * from teachers";

        BeanPropertyRowMapper<Teacher> mapper = BeanPropertyRowMapper.newInstance(Teacher.class);

        return jdbcTemplate.query(sql, mapper);
    }

    public void save(Teacher teacher) {
        var sql = "insert into teachers (full_name,subject,experience,photo,cv) values(?,?,?,?,?)";
        jdbcTemplate.update(sql,
                teacher.getFullName(),
                teacher.getSubject(),
                teacher.getExperience(),
                teacher.getPhoto(),
                teacher.getCv());
    }

    public void delete(Integer id) {
        var sql = "delete from teachers where id = ?";
        jdbcTemplate.update(sql, id);
    }

}
