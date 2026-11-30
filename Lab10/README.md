# Лабораторная 10. XML-парсер

Событийный SAX-парсер строит узлы DefaultMutableTreeNode с помощью стека. Элементы, текст и CDATA отображаются в JTree. Атрибуты отклоняются по условию задания. Чтение выполняется в SwingWorker. DTD и внешние сущности отключены. В окне выберите Lab10/example.xml. Ошибки синтаксиса показываются пользователю.

## Запуск

Из корня комплекта после сборки:

```powershell
java '-Dfile.encoding=UTF-8' -cp build practice.xml.XmlTreeApp
```
