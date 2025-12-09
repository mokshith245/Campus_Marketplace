-- V2__Insert_sample_categories.sql
-- Insert default categories for marketplace

INSERT INTO categories (name, slug, description, icon, color, display_order) VALUES
('Electronics', 'electronics', 'Laptops, phones, tablets, and electronic accessories', 'fas fa-laptop', '#3B82F6', 1),
('Books & Study Materials', 'books-study', 'Textbooks, reference books, study guides, and academic materials', 'fas fa-book', '#10B981', 2),
('Furniture', 'furniture', 'Desk chairs, tables, storage solutions, and room furniture', 'fas fa-couch', '#8B5CF6', 3),
('Clothing & Accessories', 'clothing', 'Clothes, shoes, bags, and fashion accessories', 'fas fa-tshirt', '#F59E0B', 4),
('Sports & Recreation', 'sports', 'Sports equipment, gym gear, bikes, and recreational items', 'fas fa-dumbbell', '#EF4444', 5),
('Home & Kitchen', 'home-kitchen', 'Kitchen appliances, home decor, and household items', 'fas fa-home', '#06B6D4', 6),
('Art & Craft Supplies', 'art-craft', 'Art materials, craft supplies, and creative tools', 'fas fa-palette', '#EC4899', 7),
('Musical Instruments', 'music', 'Guitars, keyboards, and other musical instruments', 'fas fa-music', '#84CC16', 8),
('Transportation', 'transportation', 'Bikes, scooters, and transportation accessories', 'fas fa-bicycle', '#F97316', 9),
('Other', 'other', 'Miscellaneous items that don''t fit other categories', 'fas fa-ellipsis-h', '#6B7280', 10);

-- Insert subcategories for Electronics
INSERT INTO categories (name, slug, description, parent_id, display_order) VALUES
('Laptops & Computers', 'laptops-computers', 'Desktop computers, laptops, and computer accessories', 1, 1),
('Mobile Phones', 'mobile-phones', 'Smartphones, basic phones, and mobile accessories', 1, 2),
('Tablets & E-readers', 'tablets-ereaders', 'Tablets, e-readers, and related accessories', 1, 3),
('Audio & Headphones', 'audio-headphones', 'Headphones, speakers, and audio equipment', 1, 4),
('Gaming', 'gaming', 'Gaming consoles, games, and gaming accessories', 1, 5),
('Cameras & Photography', 'cameras', 'Digital cameras, lenses, and photography equipment', 1, 6);

-- Insert subcategories for Books & Study Materials
INSERT INTO categories (name, slug, description, parent_id, display_order) VALUES
('Textbooks', 'textbooks', 'Course textbooks for various subjects', 2, 1),
('Reference Books', 'reference-books', 'Dictionaries, encyclopedias, and reference materials', 2, 2),
('Study Guides', 'study-guides', 'Test prep books and study guides', 2, 3),
('Fiction & Literature', 'fiction-literature', 'Novels, poetry, and literary works', 2, 4),
('Stationery', 'stationery', 'Notebooks, pens, and writing materials', 2, 5);

-- Insert subcategories for Furniture
INSERT INTO categories (name, slug, description, parent_id, display_order) VALUES
('Desk & Office', 'desk-office', 'Desks, office chairs, and study furniture', 3, 1),
('Bedroom', 'bedroom', 'Beds, mattresses, and bedroom furniture', 3, 2),
('Storage', 'storage', 'Shelves, drawers, and storage solutions', 3, 3),
('Seating', 'seating', 'Chairs, sofas, and seating furniture', 3, 4);