# CrptApi

Класс для работы с API «Честного знака» (создание документа для ввода в оборот).  
Поддерживает ограничение количества запросов в заданный интервал времени. Реализация потокобезопасна.

## Конструктор, который я использовал

```java
public CrptApi(TimeUnit timeUnit, int requestLimit, long interval)
```

- **timeUnit** – единица времени (секунда, минута и т.д.)
- **requestLimit** – максимально допустимое число запросов
- **interval** – интервал в указанных единицах времени
  
Если лимит превышен, выполнение запроса блокируется до разрешённого момента.

## Зависимости:
- Java 11+ (HttpClient, ObjectMapper)
- Jackson (для JSON-сериализации)

 ## **Автор:** Коновалов Антон  
[![Email](https://img.shields.io/badge/Email-sazakimaedaa%40gmail.com-blue?style=flat&logo=gmail)](mailto:sazakimaedaa@gmail.com)  
[![Telegram](https://img.shields.io/badge/Telegram-%40SazakiMaeda-blue?style=flat&logo=telegram)](https://t.me/sazakimaeda)  
