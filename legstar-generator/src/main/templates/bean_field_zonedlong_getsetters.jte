@import org.legstar.cobol.generator.model.RenderingModel
@import org.legstar.cobol.generator.model.RenderingZonedLong
@param RenderingModel model
@param RenderingZonedLong field

!{var fieldName = field.fieldName();}

    public Long@if(field.isArray())[]@endif ${field.getterName()}() {
        return ${fieldName};
    }

    public void ${field.setterName()}(Long@if(field.isArray())[]@endif ${fieldName}) {
        this.${fieldName} = ${fieldName};
    }