@import org.legstar.cobol.generator.model.RenderingModel
@import org.legstar.cobol.generator.model.RenderingZonedInteger
@param RenderingModel model
@param RenderingZonedInteger field

@if(field.isArray())
@template.bean_field_array_declare(field.array())
@endif
    @CobolZonedInteger(cobolName = "${field.cobolName()}", totalDigits = ${field.totalDigits()}@if(field.signed()), signed = true@endif@if(field.signLeading()), signLeading = true@endif@if(field.signSeparate()), signSeparate = true@endif@if(field.blankWhenZero()), blankWhenZero = true@endif@if(field.odoObject()), odoObject = true@endif)
    private Integer@if(field.isArray())[]@endif ${field.fieldName()};