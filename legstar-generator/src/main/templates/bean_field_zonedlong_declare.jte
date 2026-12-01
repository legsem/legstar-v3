@import org.legstar.cobol.generator.model.RenderingModel
@import org.legstar.cobol.generator.model.RenderingZonedLong
@param RenderingModel model
@param RenderingZonedLong field

@if(field.isArray())
@template.bean_field_array_declare(field.array())
@endif
    @CobolZonedLong(cobolName = "${field.cobolName()}", totalDigits = ${field.totalDigits()}@if(field.signed()), signed = true@endif@if(field.signLeading()), signLeading = true@endif@if(field.signSeparate()), signSeparate = true@endif@if(field.blankWhenZero()), blankWhenZero = true@endif@if(field.odoObject()), odoObject = true@endif)
    private Long@if(field.isArray())[]@endif ${field.fieldName()};