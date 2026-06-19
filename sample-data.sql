-- Sample seed data for Engineering Standards Search Engine
-- Run after the app creates the schema, or via a migration tool

INSERT INTO standards (title, category, description, keywords, standard_code, published_date, organization, status) VALUES
('Structural Steel Standard', 'Materials', 'Specification for carbon structural steel used in construction, bridges, and general engineering applications.', 'steel, structural, construction, tensile strength, carbon', 'ASTM-A36', '2019-03-12', 'ASTM', 'ACTIVE'),
('Quality Management Systems', 'Quality', 'Requirements for a quality management system used by organizations to consistently provide products and services.', 'quality, management, ISO 9001, certification', 'ISO-9001', '2015-09-23', 'ISO', 'ACTIVE'),
('Electrical Installations Safety Code', 'Electrical', 'Safety requirements for electrical installations in buildings and industrial facilities.', 'electrical, safety, wiring, low voltage', 'IEC-60364', '2018-06-15', 'IEC', 'ACTIVE'),
('Fire Safety in Buildings', 'Safety', 'Requirements for fire prevention and protection systems in commercial and residential structures.', 'fire, safety, prevention, sprinkler, evacuation', 'NFPA-101', '2021-03-10', 'NFPA', 'ACTIVE'),
('Software Quality Assurance', 'Software', 'Guidelines for software quality assurance processes including testing, validation, and verification.', 'software, quality, testing, validation, SDLC', 'IEEE-730', '2014-11-05', 'IEEE', 'ACTIVE'),
('Environmental Management Systems', 'Environmental', 'Requirements for an environmental management system to enhance environmental performance.', 'environment, sustainability, management, ISO 14001', 'ISO-14001', '2015-09-15', 'ISO', 'ACTIVE'),
('Welding Procedure Specification', 'Materials', 'Standard practices for welding procedure specifications and qualification testing.', 'welding, procedure, qualification, materials joining', 'AWS-D1.1', '2020-01-20', 'AWS', 'ACTIVE'),
('Pressure Vessel Design Code', 'Mechanical', 'Rules for construction of pressure vessels used in industrial and chemical processing applications.', 'pressure vessel, mechanical, design, safety factor', 'ASME-BPVC', '2017-07-01', 'ASME', 'ACTIVE'),
('Network Security Controls', 'Cybersecurity', 'Framework for information security controls applicable to network infrastructure.', 'cybersecurity, network, security, controls, infrastructure', 'ISO-27001', '2022-10-25', 'ISO', 'ACTIVE'),
('Concrete Structural Design', 'Construction', 'Requirements for the structural design of concrete buildings and structures.', 'concrete, structural, design, building code', 'ACI-318', '2019-05-18', 'ACI', 'ACTIVE'),
('Legacy Refrigerant Standard', 'Mechanical', 'Older specification for refrigerant handling, superseded by updated environmental regulations.', 'refrigerant, HVAC, legacy', 'ASHRAE-15-2010', '2010-01-01', 'ASHRAE', 'SUPERSEDED'),
('Robotics Safety Requirements', 'Robotics', 'Safety requirements for industrial robots and robotic system integration.', 'robotics, safety, automation, industrial', 'ISO-10218', '2016-08-30', 'ISO', 'ACTIVE');
