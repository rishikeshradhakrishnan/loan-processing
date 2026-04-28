DROP TABLE IF EXISTS `applications`;
CREATE TABLE `applications` (
  `applicationid` CHAR(36) NOT NULL,
  `loantype` varchar(10) NOT NULL,
  `amount` bigint(20) DEFAULT NULL,
  `customerid` bigint(20) DEFAULT NULL,
  `applicationstatus` varchar(10) DEFAULT NULL,
  PRIMARY KEY (`applicationid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

DROP TABLE IF EXISTS `customer`;
CREATE TABLE `customer` (
  `id` bigint(20) NOT NULL,
  `name` varchar(100) NOT NULL,
  `shippingaddress` varchar(255) DEFAULT NULL,
  `telephone` varchar(50) DEFAULT NULL,
  `level` varchar(50) DEFAULT NULL,
  `email` varchar(255) DEFAULT NULL,
  `creditscore` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

INSERT INTO `customer` (id, name, shippingaddress, telephone, level, email, creditscore) VALUES
  (1, 'Garth Lara', '3160 Nibh Av.', '1-972-689-3830', 'Platinum', 'GarthLara@loanbank.com', 798),
  (91, 'Mark Trujillo', '964-3467 Quis Rd.', '1-441-860-0992', 'Silver', 'MarkTrujillo@loanbank.com', 618);
