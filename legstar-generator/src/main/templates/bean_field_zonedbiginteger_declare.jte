@import org.legstar.cobol.generator.model.RenderingModel
@import org.legstar.cobol.generator.model.RenderingZonedBigInteger
@param RenderingModel model
@param RenderingZonedBigInteger field

@if(field.isArray())
@template.bean_field_array_declare(field.array())
@endif
    @CobolZonedBigInteger(cobolName = "${field.cobolName()}", totalDigits = ${field.totalDigits()}@if(field.signed()), signed = true@endif@if(field.signLeading()), signLeading = true@endif@if(field.signSeparate()), signSeparate = true@endif@if(field.blankWhenZero()), blankWhenZero = true@endif@if(field.odoObject()), odoObject = true@endif)
    private java.math.BigInteger@if(field.isArray())[]@endif ${field.fieldName()};