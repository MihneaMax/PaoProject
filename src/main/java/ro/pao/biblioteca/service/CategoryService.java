package ro.pao.biblioteca.service;

import ro.pao.biblioteca.dao.CategoryDao;
import ro.pao.biblioteca.exception.NotFoundException;
import ro.pao.biblioteca.model.Category;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CategoryService {
    private final CategoryDao categoryDao = new CategoryDao();
    private final AuditService audit = AuditService.getInstance();

    public int addCategory(Category category) throws SQLException {
        int id = categoryDao.insert(category);
        category.setId(id);
        audit.log("adauga_categorie");
        return id;
    }

    public Category getCategory(int id) throws SQLException, NotFoundException {
        Category category = categoryDao.findById(id);
        if (category == null) {
            throw new NotFoundException("Categoria cu id " + id + " nu exista.");
        }
        audit.log("citeste_categorie");
        return category;
    }

    public List<Category> listCategories() throws SQLException {
        audit.log("listeaza_categorii");
        return categoryDao.findAll();
    }

    /** HashMap pentru acces rapid id -> categorie. */
    public Map<Integer, Category> getCategoryMap() throws SQLException {
        HashMap<Integer, Category> map = new HashMap<>();
        for (Category c : categoryDao.findAll()) {
            map.put(c.getId(), c);
        }
        audit.log("map_categorii");
        return map;
    }

    public void deleteCategory(int id) throws SQLException, NotFoundException {
        if (!categoryDao.delete(id)) {
            throw new NotFoundException("Categoria cu id " + id + " nu exista.");
        }
        audit.log("sterge_categorie");
    }
}
